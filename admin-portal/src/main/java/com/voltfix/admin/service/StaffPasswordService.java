package com.voltfix.admin.service;

import com.voltfix.entity.PasswordResetToken;
import com.voltfix.entity.Role;
import com.voltfix.entity.UserAccount;
import com.voltfix.repository.UserAccountRepository;
import com.voltfix.service.PasswordResetTokenService;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class StaffPasswordService {
    private final UserAccountRepository users;
    private final PasswordResetTokenService resetTokens;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final boolean mailEnabled;
    private final String fromAddress;
    private final String portalBaseUrl;
    private final String adminRecoveryEmail;

    public StaffPasswordService(UserAccountRepository users,
                                PasswordResetTokenService resetTokens,
                                PasswordEncoder passwordEncoder,
                                JavaMailSender mailSender,
                                @Value("${voltfix.mail.enabled:false}") boolean mailEnabled,
                                @Value("${voltfix.mail.from:}") String fromAddress,
                                @Value("${voltfix.password-reset.base-url:http://localhost:8081}") String portalBaseUrl,
                                @Value("${voltfix.password-reset.admin-email:}") String adminRecoveryEmail) {
        this.users = users;
        this.resetTokens = resetTokens;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.mailEnabled = mailEnabled;
        this.fromAddress = fromAddress;
        this.portalBaseUrl = portalBaseUrl;
        this.adminRecoveryEmail = adminRecoveryEmail;
    }

    @Transactional
    public void requestReset(String rawEmail) {
        if (!mailEnabled || fromAddress == null || fromAddress.isBlank())
            throw new IllegalStateException("Password reset email is not configured yet.");

        String email = rawEmail == null ? "" : rawEmail.trim().toLowerCase(Locale.ROOT);
        if (email.isBlank() || email.length() > 120) return;
        UserAccount user = users.findByEmailIgnoreCase(email).filter(UserAccount::isActive).orElse(null);
        if (user == null) return;

        String recipient = user.getRole() == Role.ADMIN && adminRecoveryEmail != null && !adminRecoveryEmail.isBlank()
                ? adminRecoveryEmail.trim() : user.getEmail();
        String token = resetTokens.issueStaffToken(user.getId()).orElse(null);
        if (token == null) return;
        String link = portalBaseUrl.replaceAll("/+$", "") + "/#/reset-password?token="
                + URLEncoder.encode(token, StandardCharsets.UTF_8);
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, StandardCharsets.UTF_8.name());
            helper.setFrom(fromAddress);
            helper.setTo(recipient);
            helper.setSubject("Reset your VoltFix password");
            helper.setText("A password reset was requested for your VoltFix account.\n\n"
                    + "Use this one-time link within 15 minutes:\n" + link + "\n\n"
                    + "If you did not request this, you can ignore this email.", false);
            mailSender.send(message);
        } catch (MailException | jakarta.mail.MessagingException ex) {
            throw new IllegalStateException("Unable to send the password reset email.", ex);
        }
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        validateNewPassword(newPassword);
        PasswordResetToken token = resetTokens.consumeStaffToken(rawToken)
                .orElseThrow(() -> new IllegalArgumentException("This reset link is invalid or expired. Request a new one."));
        UserAccount user = users.findById(token.getAccountId())
                .filter(UserAccount::isActive)
                .orElseThrow(() -> new IllegalArgumentException("This reset link is invalid or expired. Request a new one."));
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        users.save(user);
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
