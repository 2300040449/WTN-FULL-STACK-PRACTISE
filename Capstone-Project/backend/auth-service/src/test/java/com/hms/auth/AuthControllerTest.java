package com.hms.auth;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hms.auth.controller.AuthController;
import com.hms.auth.model.User;
import com.hms.auth.security.JwtAuthFilter;
import com.hms.auth.security.JwtService;
import com.hms.auth.service.AuthService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuthController.class)
@Import({JwtAuthFilter.class, JwtService.class})
@TestPropertySource(properties = {
        "hms.jwt.secret=test-only-super-secret-signing-key-32bytes!",
        "hms.jwt.issuer=hms-auth-service",
        "hms.jwt.expiration-ms=3600000"
})
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtService jwtService;
    @MockitoBean private AuthService authService;

    @Test
    void shouldEnforceJwtAndAdminAuthorizationOnAuthEndpoints() throws Exception {
        // Missing JWT -> 401
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());

        User patient = new User();
        patient.setUserId(10L);
        patient.setUsername("pat1");
        patient.setEmail("pat1@hms.local");
        patient.setRole(User.Role.PATIENT);
        String patientToken = jwtService.generateToken(patient);

        when(authService.getUserById(10L)).thenReturn(patient);
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("PATIENT"));

        // Patient trying to provision a doctor -> 403
        mockMvc.perform(post("/api/auth/provision-doctor")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"dr_test\",\"email\":\"dr@hms.local\",\"password\":\"StrongPass1!\"}"))
                .andExpect(status().isForbidden());

        User admin = new User();
        admin.setUserId(1L);
        admin.setUsername("admin");
        admin.setEmail("admin@hms.local");
        admin.setRole(User.Role.ADMIN);
        String adminToken = jwtService.generateToken(admin);

        User doctor = new User();
        doctor.setUserId(22L);
        doctor.setUsername("dr_test");
        doctor.setEmail("dr@hms.local");
        doctor.setRole(User.Role.DOCTOR);
        when(authService.provisionDoctor(anyString(), anyString(), anyString())).thenReturn(doctor);

        // Admin provisioning a doctor -> 201
        mockMvc.perform(post("/api/auth/provision-doctor")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"dr_test\",\"email\":\"dr@hms.local\",\"password\":\"StrongPass1!\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("DOCTOR"));

        when(authService.listUsers()).thenReturn(List.of(admin, doctor));
        mockMvc.perform(get("/api/auth/users")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
