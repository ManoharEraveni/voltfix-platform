package com.voltfix.repository;

import com.voltfix.entity.FuelEmergencyRequest;
import com.voltfix.entity.FuelEmergencyStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FuelEmergencyRequestRepository extends JpaRepository<FuelEmergencyRequest, Long> {
    List<FuelEmergencyRequest> findByPetrolBunkIdOrderByCreatedAtDesc(Long petrolBunkId);

    Optional<FuelEmergencyRequest> findByRequestCodeIgnoreCaseAndCustomerPhone(String requestCode, String customerPhone);

    @Query("SELECT r FROM FuelEmergencyRequest r WHERE r.petrolBunk.id = :bunkId AND " +
            "((r.assignedMember IS NULL AND r.status = :requested) OR r.assignedMember.id = :memberId) " +
            "ORDER BY r.createdAt DESC")
    List<FuelEmergencyRequest> findAvailableForMember(@Param("bunkId") Long bunkId,
                                                       @Param("memberId") Long memberId,
                                                       @Param("requested") FuelEmergencyStatus requested);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM FuelEmergencyRequest r WHERE r.id = :id")
    Optional<FuelEmergencyRequest> findByIdForUpdate(@Param("id") Long id);
}
