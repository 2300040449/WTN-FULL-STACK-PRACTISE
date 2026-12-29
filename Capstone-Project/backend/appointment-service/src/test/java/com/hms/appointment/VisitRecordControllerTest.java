package com.hms.appointment;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hms.appointment.controller.VisitRecordController;
import com.hms.appointment.model.VisitRecord;
import com.hms.appointment.repository.VisitRecordRepository;
import com.hms.appointment.security.JwtAuthFilter;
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
import org.springframework.http.MediaType;

@WebMvcTest(VisitRecordController.class)
@TestPropertySource(properties = {
        "hms.jwt.secret=test-only-super-secret-signing-key-32bytes!",
        "hms.jwt.issuer=hms-auth-service"
})
class VisitRecordControllerTest {

    private static final String SECRET = "test-only-super-secret-signing-key-32bytes!";

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtAuthFilter jwtAuthFilter;
    @MockitoBean private VisitRecordRepository repository;

    @Test
    void shouldEnforceRoleAndOwnershipOnVisitRecords() throws Exception {
        // Missing JWT -> 401
        mockMvc.perform(get("/api/visits/patient/1"))
                .andExpect(status().isUnauthorized());

        String patient1 = makeToken(1L, "PATIENT", Instant.now().getEpochSecond() + 3600);
        String doctor1 = makeToken(5L, "DOCTOR", Instant.now().getEpochSecond() + 3600);

        // Patient #1 cannot view Patient #2 records -> 403
        mockMvc.perform(get("/api/visits/patient/2")
                        .header("Authorization", "Bearer " + patient1))
                .andExpect(status().isForbidden());

        // Patient #1 can view own records -> 200
        when(repository.findByPatientId(1L)).thenReturn(List.of());
        mockMvc.perform(get("/api/visits/patient/1")
                        .header("Authorization", "Bearer " + patient1))
                .andExpect(status().isOk());

        // Patient cannot create visit records -> 403
        mockMvc.perform(post("/api/visits")
                        .header("Authorization", "Bearer " + patient1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"appointmentId\":1,\"patientId\":1,\"doctorId\":5,\"diagnosis\":\"Migraine\",\"prescription\":\"Rest\"}"))
                .andExpect(status().isForbidden());

        // Doctor can create visit record -> 201
        when(repository.existsByAppointmentId(1L)).thenReturn(false);
        when(repository.save(any(VisitRecord.class))).thenAnswer(inv -> inv.getArgument(0));
        mockMvc.perform(post("/api/visits")
                        .header("Authorization", "Bearer " + doctor1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"appointmentId\":1,\"patientId\":1,\"doctorId\":5,\"diagnosis\":\"Migraine\",\"prescription\":\"Rest\"}"))
                .andExpect(status().isCreated());
    }

    private String makeToken(Long uid, String role, long exp) throws Exception {
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(String.format(
                        "{\"sub\":\"u%d@hms.local\",\"uid\":%d,\"role\":\"%s\",\"iss\":\"hms-auth-service\",\"exp\":%d}",
                        uid, uid, role, exp).getBytes(StandardCharsets.UTF_8));
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String sig = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(mac.doFinal((header + "." + payload).getBytes(StandardCharsets.UTF_8)));
        return header + "." + payload + "." + sig;
    }
}
