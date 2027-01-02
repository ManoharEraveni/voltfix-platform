package com.voltfix.admin.controller;

import com.voltfix.admin.service.StaffPasswordService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth/password")
public class StaffPasswordController {
    private final StaffPasswordService passwords;

    public StaffPasswordController(StaffPasswordService passwords) {
        this.passwords = passwords;
    }

    @PostMapping("/forgot")
    public ResponseEntity<Map<String, String>> forgot(@RequestBody ForgotPasswordRequest request) {
        try {
            passwords.requestReset(request.email());
            return ResponseEntity.accepted().body(Map.of("message",
                    "If an active account matches that email, a password reset link has been sent."));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("message",
                    "Password reset email is not available yet. Ask the VoltFix administrator to configure email delivery."));
        }
    }

    @PostMapping("/reset")
    public ResponseEntity<Map<String, String>> reset(@RequestBody ResetPasswordRequest request) {
        try {
            passwords.resetPassword(request.token(), request.newPassword());
            return ResponseEntity.ok(Map.of("message", "Password changed. You can sign in with your new password."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @PostMapping("/change")
    public ResponseEntity<Map<String, String>> change(@RequestBody ChangePasswordRequest request,
                                                       Authentication authentication,
                                                       HttpServletRequest httpRequest) {
        try {
            passwords.changePassword(authentication.getName(), request.currentPassword(), request.newPassword());
            HttpSession session = httpRequest.getSession(false);
            if (session != null) session.invalidate();
            return ResponseEntity.ok(Map.of("message", "Password changed. Sign in again with your new password."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    public record ForgotPasswordRequest(String email) {}
    public record ResetPasswordRequest(String token, String newPassword) {}
    public record ChangePasswordRequest(String currentPassword, String newPassword) {}
}
