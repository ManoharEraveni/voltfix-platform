package com.voltfix.repository;

import com.voltfix.entity.PasswordResetToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.QueryHints;
import jakarta.persistence.QueryHint;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    boolean existsByTokenHashAndAccountTypeAndAccountId(String tokenHash, String accountType, Long accountId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "3000"))
    Optional<PasswordResetToken> findByTokenHashAndAccountTypeAndUsedAtIsNullAndExpiresAtAfter(
            String tokenHash, String accountType, LocalDateTime now);

    Optional<PasswordResetToken> findTopByAccountTypeAndAccountIdAndCreatedAtAfterOrderByCreatedAtDesc(
            String accountType, Long accountId, LocalDateTime after);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("update PasswordResetToken t set t.usedAt = :now " +
            "where t.accountType = :accountType and t.accountId = :accountId and t.usedAt is null")
    int invalidateUnusedForAccount(@Param("accountType") String accountType,
                                   @Param("accountId") Long accountId,
                                   @Param("now") LocalDateTime now);
}
