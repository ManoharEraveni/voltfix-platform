package com.voltfix.service;

import com.voltfix.dto.BranchDistanceDto;
import com.voltfix.dto.HyderabadLocality;
import com.voltfix.entity.Branch;
import com.voltfix.entity.Role;
import com.voltfix.entity.VehicleType;
import com.voltfix.exception.BusinessException;
import com.voltfix.repository.BranchRepository;
import com.voltfix.repository.UserAccountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map;
import java.util.Optional;

@Service
public class HyderabadLocationService {

    private static final double EARTH_RADIUS_KM = 6371.0;

    // Popular Hyderabad localities with approximate real-world coordinates
    private static final List<HyderabadLocality> LOCALITIES = List.of(
            new HyderabadLocality("Ameerpet", "Central", 17.4375, 78.4483),
            new HyderabadLocality("Banjara Hills", "Central", 17.4126, 78.4482),
            new HyderabadLocality("Begumpet", "Central", 17.4447, 78.4664),
            new HyderabadLocality("Charminar / Old City", "South", 17.3616, 78.4747),
            new HyderabadLocality("Dilsukhnagar", "East", 17.3688, 78.5247),
            new HyderabadLocality("Gachibowli", "West", 17.4401, 78.3489),
            new HyderabadLocality("HITEC City", "West", 17.4435, 78.3772),
            new HyderabadLocality("Jubilee Hills", "Central", 17.4326, 78.4071),
            new HyderabadLocality("Kondapur", "West", 17.4600, 78.3568),
            new HyderabadLocality("Kukatpally (KPHB)", "North-West", 17.4948, 78.3996),
            new HyderabadLocality("LB Nagar", "East", 17.3457, 78.5522),
            new HyderabadLocality("Madhapur", "West", 17.4483, 78.3915),
            new HyderabadLocality("Manikonda", "West", 17.4058, 78.3827),
            new HyderabadLocality("Mehdipatnam", "South-West", 17.3916, 78.4400),
            new HyderabadLocality("Miyapur", "North-West", 17.4968, 78.3614),
            new HyderabadLocality("Nizampet", "North-West", 17.5162, 78.3853),
            new HyderabadLocality("Secunderabad", "North", 17.4399, 78.4983),
            new HyderabadLocality("Somajiguda", "Central", 17.4239, 78.4586),
            new HyderabadLocality("SR Nagar", "Central", 17.4438, 78.4422),
            new HyderabadLocality("Tarnaka", "North-East", 17.4281, 78.5320),
            new HyderabadLocality("Tolichowki", "West", 17.3982, 78.4149),
            new HyderabadLocality("Uppal", "East", 17.4018, 78.5602)
    );

    private final BranchRepository branchRepository;
    private final UserAccountRepository userAccountRepository;

    public HyderabadLocationService(BranchRepository branchRepository,
                                    UserAccountRepository userAccountRepository) {
        this.branchRepository = branchRepository;
        this.userAccountRepository = userAccountRepository;
    }

    public List<HyderabadLocality> getLocalities() {
        return LOCALITIES;
    }

    public Optional<HyderabadLocality> findLocalityByName(String areaName) {
        if (areaName == null || areaName.isBlank()) {
            return Optional.empty();
        }
        return LOCALITIES.stream()
                .filter(l -> l.name().equalsIgnoreCase(areaName.trim()))
                .findFirst();
    }

    public double[] resolveCoordinates(String areaName, Double lat, Double lng) {
        if (lat != null && lng != null && lat > 16.5 && lat < 18.5 && lng > 77.5 && lng < 79.5) {
            return new double[]{lat, lng};
        }
        return findLocalityByName(areaName)
                .map(l -> new double[]{l.latitude(), l.longitude()})
                .orElse(new double[]{17.4375, 78.4483}); // Default center: Ameerpet, Hyderabad
    }

    /**
     * Haversine formula to calculate straight-line distance in km between two GPS points,
     * multiplied by a modest 1.25x city road factor for realistic Hyderabad travel distance.
     */
    public BigDecimal calculateRoadDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double roadKm = EARTH_RADIUS_KM * c * 1.25;
        return BigDecimal.valueOf(Math.max(0.5, roadKm)).setScale(1, RoundingMode.HALF_UP);
    }

    public int estimateArrivalMinutes(BigDecimal distanceKm) {
        // Rough Hyderabad city bike mechanic speed ~22 km/h + 15 min dispatch buffer
        int travelMinutes = (int) Math.ceil((distanceKm.doubleValue() / 22.0) * 60.0);
        return Math.max(25, Math.min(180, travelMinutes + 15));
    }

    public List<BranchDistanceDto> rankBranchesByDistance(double userLat, double userLng) {
        return rankBranchesByDistance(userLat, userLng, null);
    }

    public List<BranchDistanceDto> rankBranchesByDistance(double userLat, double userLng, VehicleType vehicleType) {
        List<Branch> branches = branchRepository.findByActiveTrueOrderByNameAsc();
        if (vehicleType != null) {
            branches = branches.stream()
                    .filter(branch -> branch.getSupportedVehicleTypes().contains(vehicleType))
                    .toList();
        }
        if (branches.isEmpty()) return List.of();
        List<Long> branchIds = branches.stream().map(Branch::getId).toList();
        Map<Long, Long> mechanicCounts = userAccountRepository.countActiveByRoleAndBranchIds(Role.MECHANIC, branchIds)
                .stream().collect(java.util.stream.Collectors.toMap(
                        UserAccountRepository.MechanicCountByBranch::getBranchId,
                        UserAccountRepository.MechanicCountByBranch::getMechanicCount));
        return branches.stream()
                .map(branch -> {
                    BigDecimal dist = calculateRoadDistanceKm(userLat, userLng, branch.getLatitude(), branch.getLongitude());
                    int mechCount = Math.toIntExact(mechanicCounts.getOrDefault(branch.getId(), 0L));
                    return new BranchDistanceDto(branch, dist, estimateArrivalMinutes(dist), mechCount);
                })
                .sorted(Comparator.comparing(BranchDistanceDto::distanceKm))
                .toList();
    }

    public BranchDistanceDto findNearestBranch(double userLat, double userLng) {
        return findNearestBranch(userLat, userLng, null);
    }

    public BranchDistanceDto findNearestBranch(double userLat, double userLng, VehicleType vehicleType) {
        List<BranchDistanceDto> ranked = rankBranchesByDistance(userLat, userLng, vehicleType);
        if (ranked.isEmpty()) {
            throw new BusinessException(vehicleType == null
                    ? "No active repair hubs are configured."
                    : "No active hub currently supports " + vehicleType.getDisplayName() + ".");
        }
        return ranked.get(0);
    }
}
