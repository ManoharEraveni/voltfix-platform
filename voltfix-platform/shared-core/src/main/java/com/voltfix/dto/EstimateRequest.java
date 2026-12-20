package com.voltfix.dto;

import com.voltfix.entity.ServiceMode;
import com.voltfix.entity.UrgencyLevel;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class EstimateRequest {

    @NotEmpty(message = "Select at least one repair service")
    private List<Long> serviceIds;

    @NotNull(message = "Service mode is required")
    private ServiceMode serviceMode = ServiceMode.DOORSTEP;

    private UrgencyLevel urgencyLevel = UrgencyLevel.STANDARD;

    private Long branchId;
    private String areaName;
    private Double latitude;
    private Double longitude;

    public List<Long> getServiceIds() { return serviceIds; }
    public void setServiceIds(List<Long> serviceIds) { this.serviceIds = serviceIds; }

    public ServiceMode getServiceMode() { return serviceMode; }
    public void setServiceMode(ServiceMode serviceMode) { this.serviceMode = serviceMode; }

    public UrgencyLevel getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(UrgencyLevel urgencyLevel) { this.urgencyLevel = urgencyLevel; }

    public Long getBranchId() { return branchId; }
    public void setBranchId(Long branchId) { this.branchId = branchId; }

    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
}
