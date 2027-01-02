package com.voltfix.repository;

import com.voltfix.entity.PetrolBunk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PetrolBunkRepository extends JpaRepository<PetrolBunk, Long> {
    List<PetrolBunk> findByActiveTrue();
}
