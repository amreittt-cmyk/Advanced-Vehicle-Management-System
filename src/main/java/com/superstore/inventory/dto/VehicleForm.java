package com.superstore.inventory.dto;

import com.superstore.inventory.model.VehicleStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record VehicleForm(
    @NotBlank String stockNumber,
    @NotBlank String vin,
    @NotNull @Min(2005) Integer year,
    @NotBlank String make,
    @NotBlank String model,
    String trimLevel,
    String bodyType,
    String color,
    String fuelType,
    String transmission,
    String drivetrain,
    String engine,
    @NotNull @Min(0) Integer mileage,
    @NotNull @DecimalMin("0.0") BigDecimal acquisitionCost,
    @NotNull @DecimalMin("0.0") BigDecimal showroomPrice,
    String imageUrl,
    String imageGalleryJson,
    String featuresSummary,
    String featuresDetail,
    String warrantyNotes,
    @NotNull VehicleStatus status,
    Long preferredGarageId
) {
}
