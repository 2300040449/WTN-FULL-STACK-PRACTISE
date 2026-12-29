package com.hms.patient.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final byte[] secretKey;
    private final String expectedIssuer;

    public JwtAuthFilter(
            @Value("${hms.jwt.secret:}") String secret,
            @Value("${hms.jwt.issuer:hms-auth-service}") String expectedIssuer) {
        this.secretKey = secret == null ? new byte[0] : secret.getBytes(StandardCharsets.UTF_8);
        this.expectedIssuer = expectedIssuer;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String path = req.getRequestURI();
        if (path.startsWith("/actuator/health")) {
            chain.doFilter(req, res);
            return;
        }
        String auth = req.getHeader(HttpHeaders.AUTHORIZATION);
        if (auth == null || !auth.startsWith("Bearer ")) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.getWriter().write("{\"message\":\"Missing or invalid Authorization header\"}");
            return;
        }
        String[] claims = verifyAndExtract(auth.substring(7).trim());
        if (claims == null) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.getWriter().write("{\"message\":\"Invalid or expired JWT\"}");
            return;
        }
        req.setAttribute("hmsUserId", Long.valueOf(claims[0]));
        req.setAttribute("hmsUserRole", claims[1]);
        chain.doFilter(req, res);
    }

    public String[] verifyAndExtract(String token) {
        if (secretKey.length == 0 || token == null) return null;
        String[] parts = token.split("\\.");
        if (parts.length != 3) return null;
        if (!constantTimeEquals(sign(parts[0] + "." + parts[1]), parts[2])) return null;
        try {
            String json = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            long exp = Long.parseLong(extractValue(json, "\"exp\":", true));
            if (Instant.now().getEpochSecond() >= exp) return null;
            if (!json.contains("\"iss\":\"" + expectedIssuer + "\"")) return null;
            String uid = extractValue(json, "\"uid\":", true);
            String role = extractValue(json, "\"role\":\"", false);
            return new String[]{uid, role};
        } catch (Exception e) {
            return null;
        }
    }

    private String extractValue(String json, String key, boolean numeric) {
        int idx = json.indexOf(key);
        if (idx < 0) throw new IllegalArgumentException("Missing " + key);
        String rest = json.substring(idx + key.length());
        return numeric ? rest.replaceAll("[^0-9].*$", "") : rest.substring(0, rest.indexOf('"'));
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretKey, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("JWT sign failed", e);
        }
    }

    private boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) return false;
        int r = 0;
        for (int i = 0; i < a.length(); i++) r |= a.charAt(i) ^ b.charAt(i);
        return r == 0;
    }
}
