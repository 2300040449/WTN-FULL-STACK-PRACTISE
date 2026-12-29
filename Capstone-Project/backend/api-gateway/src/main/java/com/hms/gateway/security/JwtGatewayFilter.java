package com.hms.gateway.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import reactor.core.publisher.Mono;

/**
 * Validates HS256 JWT tokens on all protected routes entering the API Gateway.
 * Public routes: /api/auth/login, /api/auth/register, /api/auth/logout, /actuator/health.
 * Does not trust client-supplied role or user-id headers.
 */
@Component
public class JwtGatewayFilter implements GlobalFilter, Ordered {

    private final byte[] secretKey;
    private final String expectedIssuer;

    public JwtGatewayFilter(
            @Value("${hms.jwt.secret:}") String secret,
            @Value("${hms.jwt.issuer:hms-auth-service}") String expectedIssuer) {
        this.secretKey = secret == null ? new byte[0] : secret.getBytes(StandardCharsets.UTF_8);
        this.expectedIssuer = expectedIssuer;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (isPublicPath(path)) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7).trim();
        if (!isValidToken(token)) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        // Strip any untrusted client-supplied identity/role headers
        ServerHttpRequest sanitized = exchange.getRequest().mutate()
                .headers(h -> {
                    h.remove("X-User-Role");
                    h.remove("X-User-Id");
                })
                .build();
        return chain.filter(exchange.mutate().request(sanitized).build());
    }

    public boolean isValidToken(String token) {
        if (secretKey.length == 0 || token == null) return false;
        String[] parts = token.split("\\.");
        if (parts.length != 3) return false;
        String expectedSig = sign(parts[0] + "." + parts[1]);
        if (!constantTimeEquals(expectedSig, parts[2])) return false;

        try {
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            long exp = extractLongClaim(payload, "\"exp\":");
            if (Instant.now().getEpochSecond() >= exp) return false;
            return payload.contains("\"iss\":\"" + expectedIssuer + "\"");
        } catch (Exception ex) {
            return false;
        }
    }

    private boolean isPublicPath(String path) {
        return path.startsWith("/api/auth/login")
                || path.startsWith("/api/auth/register")
                || path.startsWith("/api/auth/logout")
                || path.startsWith("/actuator/health");
    }

    private long extractLongClaim(String json, String key) {
        int idx = json.indexOf(key);
        if (idx < 0) throw new IllegalArgumentException("Missing claim: " + key);
        String rest = json.substring(idx + key.length()).replaceAll("[^0-9].*$", "");
        return Long.parseLong(rest);
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretKey, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("JWT verification failed", e);
        }
    }

    private boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) return false;
        int r = 0;
        for (int i = 0; i < a.length(); i++) {
            r |= a.charAt(i) ^ b.charAt(i);
        }
        return r == 0;
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
