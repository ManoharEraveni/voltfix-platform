package com.voltfix.repository;

import com.voltfix.entity.HubServiceOffering;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface HubServiceOfferingRepository extends JpaRepository<HubServiceOffering, Long> {
    List<HubServiceOffering> findByBranchId(Long branchId);
    List<HubServiceOffering> findByBranchIdAndAvailableTrue(Long branchId);
    Optional<HubServiceOffering> findByBranchIdAndServiceId(Long branchId, Long serviceId);
    List<HubServiceOffering> findByServiceId(Long serviceId);
}
