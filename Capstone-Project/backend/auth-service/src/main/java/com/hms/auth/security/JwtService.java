package com.hms.auth.security;

import com.hms.auth.model.User;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    public record JwtClaims(Long userId, String email, String role) {}

    private static final Pattern UID_PATTERN = Pattern.compile("\"uid\":(\\d+)");
    private static final Pattern SUB_PATTERN = Pattern.compile("\"sub\":\"([^\"]+)\"");
    private static final Pattern ROLE_PATTERN = Pattern.compile("\"role\":\"([^\"]+)\"");
    private static final Pattern ISS_PATTERN = Pattern.compile("\"iss\":\"([^\"]+)\"");
    private static final Pattern EXP_PATTERN = Pattern.compile("\"exp\":(\\d+)");

    private final byte[] secretKey;
    private final String issuer;
    private final long expirationMs;

    public JwtService(
            @Value("${hms.jwt.secret:}") String secret,
            @Value("${hms.jwt.issuer:hms-auth-service}") String issuer,
            @Value("${hms.jwt.expiration-ms:3600000}") long expirationMs) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("JWT_SECRET environment variable must be configured");
        }
        this.secretKey = secret.getBytes(StandardCharsets.UTF_8);
        this.issuer = issuer;
        this.expirationMs = expirationMs;
    }

    public String generateToken(User user) {
        long now = Instant.now().getEpochSecond();
        long exp = now + (expirationMs / 1000);
        String header = base64Url("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String payload = base64Url(String.format(
                "{\"sub\":\"%s\",\"uid\":%d,\"role\":\"%s\",\"iss\":\"%s\",\"iat\":%d,\"exp\":%d}",
                user.getEmail(), user.getUserId(), user.getRole().name(), issuer, now, exp));
        String signature = sign(header + "." + payload);
        return header + "." + payload + "." + signature;
    }

    public boolean isValidToken(String token) {
        return extractClaims(token) != null;
    }

    public JwtClaims extractClaims(String token) {
        if (token == null) return null;
        String[] parts = token.split("\\.");
        if (parts.length != 3) return null;
        String expected = sign(parts[0] + "." + parts[1]);
        if (!constantTimeEquals(expected, parts[2])) return null;
        try {
            String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            Matcher expM = EXP_PATTERN.matcher(payloadJson);
            if (!expM.find() || Instant.now().getEpochSecond() >= Long.parseLong(expM.group(1))) {
                return null;
            }
            Matcher issM = ISS_PATTERN.matcher(payloadJson);
            if (!issM.find() || !issuer.equals(issM.group(1))) {
                return null;
            }
            Matcher uidM = UID_PATTERN.matcher(payloadJson);
            Matcher subM = SUB_PATTERN.matcher(payloadJson);
            Matcher roleM = ROLE_PATTERN.matcher(payloadJson);
            if (!uidM.find() || !subM.find() || !roleM.find()) {
                return null;
            }
            return new JwtClaims(Long.parseLong(uidM.group(1)), subM.group(1), roleM.group(1));
        } catch (Exception e) {
            return null;
        }
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretKey, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to sign JWT", e);
        }
    }

    private String base64Url(String value) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) return false;
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}
