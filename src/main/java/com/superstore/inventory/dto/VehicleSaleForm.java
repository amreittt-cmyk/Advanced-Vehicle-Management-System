package com.superstore.inventory.dto;

import com.superstore.inventory.model.SalePaymentMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record VehicleSaleForm(
    @NotNull Long vehicleId,
    @NotNull Long customerId,
    @NotNull @DecimalMin("0.0") BigDecimal saleAmount,
    @NotNull SalePaymentMode paymentMode,
    @NotNull Boolean paidInFull,
    @NotNull Boolean ownershipPaperworkPending,
    String financeProvider,
    @DecimalMin("0.0") BigDecimal downPayment,
    @DecimalMin("0.0") BigDecimal financedAmount,
    @NotBlank String salesExecutive,
    String remarks
) {
}
