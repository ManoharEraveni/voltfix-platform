package com.voltfix.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PetrolBunkCreateRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 255) String address,
        @NotBlank @Size(max = 80) String area,
        @NotBlank @Size(max = 10) String pincode,
        @NotBlank @Size(max = 20) String phone,
        @NotNull Double latitude,
        @NotNull Double longitude,
        @NotBlank @Size(max = 100) String memberName,
        @NotBlank @Email @Size(max = 120) String memberEmail,
        @NotBlank @Size(max = 20) String memberPhone,
        @NotBlank @Size(min = 8, max = 100) String memberPassword) {
}
