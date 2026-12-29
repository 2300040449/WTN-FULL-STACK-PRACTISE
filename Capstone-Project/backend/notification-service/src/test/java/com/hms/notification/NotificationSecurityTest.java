package com.hms.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hms.notification.controller.NotificationController;
import com.hms.notification.security.JwtAuthFilter;
import com.hms.notification.service.NotificationService;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(NotificationController.class)
@TestPropertySource(properties = {
        "hms.jwt.secret=test-only-super-secret-signing-key-32bytes!",
        "hms.jwt.issuer=hms-auth-service"
})
class NotificationSecurityTest {

    private static final String SECRET = "test-only-super-secret-signing-key-32bytes!";

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtAuthFilter jwtAuthFilter;
    @MockitoBean private NotificationService notificationService;

    @Test
    void shouldReturn401WhenMissingOrInvalidJwtAnd403OnCrossUserAccess() throws Exception {
        // Missing token -> 401
        mockMvc.perform(get("/api/notifications/user/1"))
                .andExpect(status().isUnauthorized());

        // Expired token -> 401
        String expired = makeToken(1L, "PATIENT", Instant.now().getEpochSecond() - 60);
        mockMvc.perform(get("/api/notifications/user/1")
                        .header("Authorization", "Bearer " + expired))
                .andExpect(status().isUnauthorized());

        // Patient #1 accessing Patient #2 -> 403
        String patient1 = makeToken(1L, "PATIENT", Instant.now().getEpochSecond() + 3600);
        mockMvc.perform(get("/api/notifications/user/2")
                        .header("Authorization", "Bearer " + patient1))
                .andExpect(status().isForbidden());

        // Patient #1 accessing own notifications -> 200
        when(notificationService.forUser(1L)).thenReturn(List.of());
        mockMvc.perform(get("/api/notifications/user/1")
                        .header("Authorization", "Bearer " + patient1))
                .andExpect(status().isOk());

        assertEquals("PATIENT", jwtAuthFilter.verifyAndExtract(patient1)[1]);
    }

    private String makeToken(Long uid, String role, long exp) throws Exception {
        String h = b64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String p = b64("{\"sub\":\"u@hms.local\",\"uid\":" + uid + ",\"role\":\"" + role + "\",\"iss\":\"hms-auth-service\",\"exp\":" + exp + "}");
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
