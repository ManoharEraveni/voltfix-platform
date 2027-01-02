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

    @PostMapping("/recover")
    public ResponseEntity<Map<String, String>> recover(@RequestBody RecoverPasswordRequest request) {
        try {
            passwords.recoverAdminPassword(request.recoveryCode(), request.newPassword());
            return ResponseEntity.ok(Map.of("message", "Admin password changed. Sign in with your new password."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("message", ex.getMessage()));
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

    public record RecoverPasswordRequest(String recoveryCode, String newPassword) {}
    public record ChangePasswordRequest(String currentPassword, String newPassword) {}
}
