package com.voltfix.repository;

import com.voltfix.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BranchRepository extends JpaRepository<Branch, Long> {
    List<Branch> findByActiveTrueOrderByNameAsc();
    Optional<Branch> findByCode(String code);
    boolean existsByCode(String code);
}
