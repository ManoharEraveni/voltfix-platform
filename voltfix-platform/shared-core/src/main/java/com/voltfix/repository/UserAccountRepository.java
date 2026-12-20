package com.voltfix.repository;

import com.voltfix.entity.Role;
import com.voltfix.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<UserAccount> findByRoleOrderByFullNameAsc(Role role);
    List<UserAccount> findByRoleAndBranchIdOrderByFullNameAsc(Role role, Long branchId);
    List<UserAccount> findByRoleAndActiveTrueAndBranchIdOrderByFullNameAsc(Role role, Long branchId);
    Optional<UserAccount> findFirstByRoleAndBranchId(Role role, Long branchId);
    long countByRoleAndActiveTrue(Role role);
}
