package com.superstore.inventory.dto;

import com.superstore.inventory.model.RepairStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RepairOrderForm(
    @NotNull Long vehicleId,
    @NotNull Long garagePartnerId,
    @NotBlank String issueReported,
    String inspectionResults,
    @NotNull @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime sentToGarageAt,
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime expectedReturnAt,
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime returnedToShowroomAt,
    @DecimalMin("0.0") BigDecimal cpMaintenanceCost,
    @DecimalMin("0.0") BigDecimal spMaintenanceCost,
    @DecimalMin("0.0") BigDecimal totalRepairCost,
    @NotNull RepairStatus status
) {
}
