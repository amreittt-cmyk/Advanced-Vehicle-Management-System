package com.superstore.inventory.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerForm(
    @NotBlank String name,
    @NotBlank String phone,
    @Email String email,
    String address,
    String driverLicenseNumber,
    String preferredMake,
    String preferredModel,
    String notes
) {
}
