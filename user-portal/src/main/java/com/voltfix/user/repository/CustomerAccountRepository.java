package com.voltfix.user.repository;

import com.voltfix.user.entity.CustomerAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CustomerAccountRepository extends JpaRepository<CustomerAccount, Long> {
    Optional<CustomerAccount> findByContactIgnoreCase(String contact);
    boolean existsByContactIgnoreCase(String contact);
}
