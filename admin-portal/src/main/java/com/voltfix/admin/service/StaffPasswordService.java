package com.voltfix.admin.service;

import com.voltfix.entity.Role;
import com.voltfix.entity.UserAccount;
import com.voltfix.repository.UserAccountRepository;
import com.voltfix.service.PasswordResetTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class StaffPasswordService {
    private final UserAccountRepository users;
    private final PasswordResetTokenService resetTokens;
    private final PasswordEncoder passwordEncoder;
    private final String adminRecoveryCode;

    public StaffPasswordService(UserAccountRepository users,
                                PasswordResetTokenService resetTokens,
                                PasswordEncoder passwordEncoder,
                                @Value("${ADMIN_RECOVERY_CODE:}") String adminRecoveryCode) {
        this.users = users;
        this.resetTokens = resetTokens;
        this.passwordEncoder = passwordEncoder;
        this.adminRecoveryCode = adminRecoveryCode;
    }

    @Transactional
    public void recoverAdminPassword(String recoveryCode, String newPassword) {
        validateNewPassword(newPassword);
        UserAccount admin = users.findByRoleOrderByFullNameAsc(Role.ADMIN).stream()
                .filter(UserAccount::isActive)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No active administrator account is available."));
        if (!resetTokens.consumeAdminRecoveryCode(recoveryCode, adminRecoveryCode, admin.getId()))
            throw new IllegalArgumentException("The recovery code is incorrect or has already been used.");
        admin.setPasswordHash(passwordEncoder.encode(newPassword));
        users.save(admin);
    }

    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword) {
        validateNewPassword(newPassword);
        UserAccount user = users.findByEmailIgnoreCase(email)
                .filter(UserAccount::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Account not found."));
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPasswordHash()))
            throw new IllegalArgumentException("Current password is incorrect.");
        if (passwordEncoder.matches(newPassword, user.getPasswordHash()))
            throw new IllegalArgumentException("Choose a password different from your current password.");
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        users.save(user);
    }

    private void validateNewPassword(String password) {
        if (password == null || password.length() < 12 || password.length() > 72)
            throw new IllegalArgumentException("Choose a password between 12 and 72 characters.");
    }
}
