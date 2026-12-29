package com.hms.auth.controller;

import com.hms.auth.model.User;
import com.hms.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record RegisterRequest(@NotBlank String username, @NotBlank @Email String email,
                                  @NotBlank @Size(min = 8) String password) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record ChangePasswordRequest(@NotBlank String currentPassword,
                                        @NotBlank @Size(min = 8) String newPassword) {}
    public record UserSummary(Long userId, String username, String email, String role, boolean active) {
        static UserSummary from(User u) {
            return new UserSummary(u.getUserId(), u.getUsername(), u.getEmail(), u.getRole().name(), u.isActive());
        }
    }

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserSummary> register(@Valid @RequestBody RegisterRequest req) {
        User created = authService.registerPatient(req.username(), req.email(), req.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(UserSummary.from(created));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req.email(), req.password()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @GetMapping("/me")
    public ResponseEntity<UserSummary> me(HttpServletRequest req) {
        Long userId = (Long) req.getAttribute("hmsUserId");
        return ResponseEntity.ok(UserSummary.from(authService.getUserById(userId)));
    }

    @GetMapping("/users")
    public List<UserSummary> listUsers(HttpServletRequest req) {
        requireAdmin(req);
        return authService.listUsers().stream().map(UserSummary::from).toList();
    }

    @PostMapping("/provision-doctor")
    public ResponseEntity<UserSummary> provisionDoctor(@Valid @RequestBody RegisterRequest req, HttpServletRequest httpReq) {
        requireAdmin(httpReq);
        User created = authService.provisionDoctor(req.username(), req.email(), req.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(UserSummary.from(created));
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<UserSummary> updateStatus(@PathVariable Long id, @RequestParam boolean active,
                                                    HttpServletRequest req) {
        requireAdmin(req);
        return ResponseEntity.ok(UserSummary.from(authService.updateUserStatus(id, active)));
    }

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(@Valid @RequestBody ChangePasswordRequest req,
                                                              HttpServletRequest httpReq) {
        Long userId = (Long) httpReq.getAttribute("hmsUserId");
        authService.changePassword(userId, req.currentPassword(), req.newPassword());
        return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
    }

    private void requireAdmin(HttpServletRequest req) {
        if (!"ADMIN".equals(String.valueOf(req.getAttribute("hmsUserRole")))) {
            throw new AccessDeniedException("Administrator privileges required");
        }
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> conflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> notFound(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<Map<String, String>> unauthorized(SecurityException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> forbidden(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", ex.getMessage()));
    }
}
