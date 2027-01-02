package com.voltfix.service;

import com.voltfix.entity.PasswordResetToken;
import com.voltfix.repository.PasswordResetTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class PasswordResetTokenService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String STAFF = "STAFF";
    private static final String ADMIN_RECOVERY = "ADMIN_RECOVERY";
    private final PasswordResetTokenRepository tokens;

    public PasswordResetTokenService(PasswordResetTokenRepository tokens) {
        this.tokens = tokens;
    }

    @Transactional
    public Optional<String> issueStaffToken(Long accountId) {
        LocalDateTime now = LocalDateTime.now();
        if (tokens.findTopByAccountTypeAndAccountIdAndCreatedAtAfterOrderByCreatedAtDesc(
                STAFF, accountId, now.minusSeconds(60)).isPresent()) return Optional.empty();
        tokens.invalidateUnusedForAccount(STAFF, accountId, now);
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokens.save(new PasswordResetToken(hash(raw), STAFF, accountId, now.plusMinutes(15)));
        return Optional.of(raw);
    }

    @Transactional
    public Optional<PasswordResetToken> consumeStaffToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank() || rawToken.length() > 100) return Optional.empty();
        Optional<PasswordResetToken> token = tokens.findByTokenHashAndAccountTypeAndUsedAtIsNullAndExpiresAtAfter(
                hash(rawToken), STAFF, LocalDateTime.now());
        token.ifPresent(value -> value.setUsedAt(LocalDateTime.now()));
        return token;
    }

    @Transactional
    public boolean consumeAdminRecoveryCode(String suppliedCode, String configuredCode, Long adminAccountId) {
        if (suppliedCode == null || configuredCode == null || configuredCode.isBlank()
                || suppliedCode.length() > 256 || adminAccountId == null) return false;
        boolean matches = MessageDigest.isEqual(
                suppliedCode.getBytes(StandardCharsets.UTF_8), configuredCode.getBytes(StandardCharsets.UTF_8));
        if (!matches) return false;
        String codeHash = hash(configuredCode);
        if (tokens.existsByTokenHashAndAccountTypeAndAccountId(codeHash, ADMIN_RECOVERY, adminAccountId)) return false;
        LocalDateTime now = LocalDateTime.now();
        PasswordResetToken usedCode = new PasswordResetToken(codeHash, ADMIN_RECOVERY, adminAccountId, now.plusYears(100));
        usedCode.setUsedAt(now);
        tokens.saveAndFlush(usedCode);
        return true;
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to protect password reset token.", ex);
        }
    }
}
