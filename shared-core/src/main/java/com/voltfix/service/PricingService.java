package com.voltfix.service;

import com.voltfix.config.PricingProperties;
import com.voltfix.dto.BranchDistanceDto;
import com.voltfix.dto.EstimateRequest;
import com.voltfix.dto.EstimateResponse;
import com.voltfix.entity.*;
import com.voltfix.exception.BusinessException;
import com.voltfix.exception.ResourceNotFoundException;
import com.voltfix.repository.BranchRepository;
import com.voltfix.repository.HubServiceOfferingRepository;
import com.voltfix.repository.RepairServiceRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PricingService {

    private final PricingProperties pricingProperties;
    private final RepairServiceRepository serviceRepository;
    private final BranchRepository branchRepository;
    private final HubServiceOfferingRepository offeringRepository;
    private final HyderabadLocationService locationService;

    public PricingService(PricingProperties pricingProperties,
                          RepairServiceRepository serviceRepository,
                          BranchRepository branchRepository,
                          HubServiceOfferingRepository offeringRepository,
                          HyderabadLocationService locationService) {
        this.pricingProperties = pricingProperties;
        this.serviceRepository = serviceRepository;
        this.branchRepository = branchRepository;
        this.offeringRepository = offeringRepository;
        this.locationService = locationService;
    }

    public EstimateResponse calculateEstimate(EstimateRequest request) {
        List<RepairService> selectedServices = serviceRepository.findByActiveTrueAndIdIn(request.getServiceIds());
        if (selectedServices.isEmpty()) {
            throw new BusinessException("Please select at least one valid repair service.");
        }
        VehicleType requestedType = selectedServices.get(0).getVehicleType();
        if (selectedServices.stream().anyMatch(service -> service.getVehicleType() != requestedType)) {
            throw new BusinessException("Choose services for one vehicle type at a time.");
        }

        double[] coords = locationService.resolveCoordinates(
                request.getAreaName(), request.getLatitude(), request.getLongitude());

        Branch branch;
        BigDecimal distanceKm;
        int etaMinutes;

        if (request.getBranchId() != null) {
            branch = branchRepository.findById(request.getBranchId())
                    .filter(Branch::isActive)
                    .orElseThrow(() -> new ResourceNotFoundException("Selected hub is currently unavailable."));
            if (!branch.getSupportedVehicleTypes().contains(requestedType)) {
                throw new BusinessException("Selected hub does not service " + requestedType.getDisplayName() + ".");
            }
            distanceKm = locationService.calculateRoadDistanceKm(
                    coords[0], coords[1], branch.getLatitude(), branch.getLongitude());
            etaMinutes = locationService.estimateArrivalMinutes(distanceKm);
        } else {
            BranchDistanceDto nearest = locationService.findNearestBranch(coords[0], coords[1], requestedType);
            branch = nearest.branch();
            distanceKm = nearest.distanceKm();
            etaMinutes = nearest.estimatedArrivalMinutes();
        }

        // Load per-hub custom rates & availability overrides
        Map<Long, HubServiceOffering> offeringsByServiceId = offeringRepository.findByBranchId(branch.getId())
                .stream()
                .collect(Collectors.toMap(o -> o.getService().getId(), o -> o, (a, b) -> a));

        BigDecimal serviceSubtotal = BigDecimal.ZERO;
        int estimatedRepairMinutes = 0;
        List<EstimateResponse.ServiceLineItem> lineItems = new ArrayList<>();

        for (RepairService svc : selectedServices) {
            HubServiceOffering offering = offeringsByServiceId.get(svc.getId());
            if (offering == null || !offering.isAvailable()) {
                throw new BusinessException("'" + svc.getName() + "' is currently unavailable at " + branch.getName() + ". Please pick another hub or uncheck it.");
            }
            BigDecimal effectivePrice = offering.getEffectivePrice();
            serviceSubtotal = serviceSubtotal.add(effectivePrice);
            estimatedRepairMinutes += svc.getEstimatedMinutes();
            lineItems.add(new EstimateResponse.ServiceLineItem(svc.getId(), svc.getName(), effectivePrice, svc.getWarrantyDays()));
        }
        serviceSubtotal = serviceSubtotal.setScale(2, RoundingMode.HALF_UP);

        PricingProperties.Pricing rules = pricingProperties.getPricing();

        BigDecimal doorstepCharge = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        String distanceNote;

        if (request.getServiceMode() == ServiceMode.DOORSTEP) {
            double extraKm = Math.max(0.0, distanceKm.doubleValue() - rules.getFreeDistanceKm());
            BigDecimal extraKmFee = rules.getPerKmRate()
                    .multiply(BigDecimal.valueOf(extraKm))
                    .setScale(2, RoundingMode.HALF_UP);
            doorstepCharge = rules.getBaseDoorstepFee().add(extraKmFee).setScale(2, RoundingMode.HALF_UP);

            if (extraKm > 0) {
                distanceNote = String.format("₹%.0f base visit + ₹%.0f/km for %.1f extra km beyond free %.0f km",
                        rules.getBaseDoorstepFee(), rules.getPerKmRate(), extraKm, rules.getFreeDistanceKm());
            } else {
                distanceNote = String.format("Flat ₹%.0f doorstep visit (within %.0f km of %s hub)",
                        rules.getBaseDoorstepFee(), rules.getFreeDistanceKm(), branch.getArea());
            }
        } else {
            distanceNote = "₹0 doorstep fee — Hub drop-in at " + branch.getName();
        }

        BigDecimal expressCharge = (request.getUrgencyLevel() == UrgencyLevel.EXPRESS)
                ? rules.getExpressSurcharge().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        BigDecimal taxableAmount = serviceSubtotal.add(doorstepCharge).add(expressCharge)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal gstAmount = taxableAmount.multiply(rules.getGstRate())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = taxableAmount.add(gstAmount)
                .setScale(2, RoundingMode.HALF_UP);

        boolean withinRadius = distanceKm.doubleValue() <= rules.getMaxServiceRadiusKm();

        return new EstimateResponse(
                branch.getId(),
                branch.getCode(),
                branch.getName(),
                branch.getArea(),
                branch.getPhone(),
                branch.getWhatsappNumber(),
                distanceKm,
                etaMinutes,
                estimatedRepairMinutes,
                lineItems,
                serviceSubtotal,
                doorstepCharge,
                expressCharge,
                taxableAmount,
                gstAmount,
                totalAmount,
                distanceNote,
                withinRadius
        );
    }

    public void recalculateBookingTotals(Booking booking) {
        BigDecimal parts = booking.getExtraPartsCharge() == null
                ? BigDecimal.ZERO
                : booking.getExtraPartsCharge().max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        booking.setExtraPartsCharge(parts);

        BigDecimal taxable = booking.getServiceSubtotal()
                .add(booking.getDoorstepCharge())
                .add(booking.getExpressCharge())
                .add(parts)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal gst = taxable.multiply(pricingProperties.getPricing().getGstRate())
                .setScale(2, RoundingMode.HALF_UP);
        booking.setGstAmount(gst);
        booking.setTotalAmount(taxable.add(gst).setScale(2, RoundingMode.HALF_UP));
    }
}
