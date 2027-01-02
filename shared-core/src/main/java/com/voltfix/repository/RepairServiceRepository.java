package com.voltfix.repository;

import com.voltfix.entity.RepairService;
import com.voltfix.entity.ServiceCategory;
import com.voltfix.entity.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RepairServiceRepository extends JpaRepository<RepairService, Long> {
    List<RepairService> findByActiveTrueOrderByVehicleTypeAscCategoryAscBasePriceAsc();
    List<RepairService> findByActiveTrueAndVehicleTypeOrderByCategoryAscBasePriceAsc(VehicleType vehicleType);
    List<RepairService> findByActiveTrueAndVehicleTypeAndCategoryOrderByBasePriceAsc(VehicleType vehicleType, ServiceCategory category);
    List<RepairService> findByActiveTrueAndIdIn(List<Long> ids);
    Optional<RepairService> findByCode(String code);
    boolean existsByCode(String code);
}
