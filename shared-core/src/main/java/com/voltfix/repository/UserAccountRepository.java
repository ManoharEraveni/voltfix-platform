package com.voltfix.repository;

import com.voltfix.entity.Role;
import com.voltfix.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.Map;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<UserAccount> findByRoleOrderByFullNameAsc(Role role);
    List<UserAccount> findByRoleAndBranchIdOrderByFullNameAsc(Role role, Long branchId);
    List<UserAccount> findByRoleAndActiveTrueAndBranchIdOrderByFullNameAsc(Role role, Long branchId);
    List<UserAccount> findByRoleAndPetrolBunkIdOrderByFullNameAsc(Role role, Long petrolBunkId);
    Optional<UserAccount> findFirstByRoleAndBranchId(Role role, Long branchId);
    long countByRoleAndActiveTrue(Role role);

    @Query("select u.branch.id as branchId, count(u) as mechanicCount from UserAccount u " +
            "where u.role = :role and u.active = true and u.branch.id in :branchIds group by u.branch.id")
    List<MechanicCountByBranch> countActiveByRoleAndBranchIds(@Param("role") Role role,
                                                               @Param("branchIds") List<Long> branchIds);

    interface MechanicCountByBranch {
        Long getBranchId();
        long getMechanicCount();
    }
}
