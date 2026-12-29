package com.hms.gateway;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hms.gateway.security.JwtGatewayFilter;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;

class JwtGatewayFilterTest {

    private static final String SECRET = "test-only-super-secret-signing-key-32bytes!";
    private static final String ISSUER = "hms-auth-service";

    @Test
    void shouldAcceptValidJwtAndRejectTamperedExpiredOrWrongIssuer() throws Exception {
        JwtGatewayFilter filter = new JwtGatewayFilter(SECRET, ISSUER);

        long future = Instant.now().getEpochSecond() + 3600;
        long past = Instant.now().getEpochSecond() - 60;

        String valid = makeToken(ISSUER, future);
        String expired = makeToken(ISSUER, past);
        String wrongIssuer = makeToken("other-issuer", future);

        assertTrue(filter.isValidToken(valid));
        assertFalse(filter.isValidToken(valid + "x"));
        assertFalse(filter.isValidToken(expired));
        assertFalse(filter.isValidToken(wrongIssuer));
        assertFalse(filter.isValidToken(null));
    }

    private String makeToken(String issuer, long exp) throws Exception {
        String h = b64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String p = b64("{\"sub\":\"u@hms.local\",\"iss\":\"" + issuer + "\",\"exp\":" + exp + "}");
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String sig = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(mac.doFinal((h + "." + p).getBytes(StandardCharsets.UTF_8)));
        return h + "." + p + "." + sig;
    }

    private String b64(String s) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }
}
