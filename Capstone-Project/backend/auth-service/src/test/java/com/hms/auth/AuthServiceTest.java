package com.hms.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.hms.auth.model.User;
import com.hms.auth.repository.UserRepository;
import com.hms.auth.security.JwtService;
import com.hms.auth.service.AuthService;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;

    @Test
    void shouldRegisterPatientOnlyLoginAndValidateJwt() {
        JwtService jwt = new JwtService("test-only-super-secret-signing-key-32bytes!", "hms-auth", 3600000);
        AuthService auth = new AuthService(userRepository, new BCryptPasswordEncoder(), jwt);

        when(userRepository.existsByEmailIgnoreCase("p@example.com")).thenReturn(false);
        when(userRepository.existsByUsernameIgnoreCase("priya")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setUserId(1L);
            return u;
        });

        User registered = auth.registerPatient("priya", "p@example.com", "StrongPass123");
        assertEquals(User.Role.PATIENT, registered.getRole());

        when(userRepository.findByEmailIgnoreCase("p@example.com")).thenReturn(Optional.of(registered));
        Map<String, Object> loginRes = auth.login("p@example.com", "StrongPass123");
        String token = (String) loginRes.get("token");

        assertTrue(jwt.isValidToken(token));
        assertFalse(jwt.isValidToken(token + "tampered"));
        assertThrows(SecurityException.class, () -> auth.login("p@example.com", "WrongPass"));
    }

    @Test
    void shouldRejectExpiredJwt() {
        JwtService expiredJwt = new JwtService("test-only-super-secret-signing-key-32bytes!", "hms-auth", -1000);
        User u = new User();
        u.setUserId(1L);
        u.setEmail("exp@example.com");
        u.setRole(User.Role.PATIENT);
        String token = expiredJwt.generateToken(u);
        assertFalse(expiredJwt.isValidToken(token));
    }
}
