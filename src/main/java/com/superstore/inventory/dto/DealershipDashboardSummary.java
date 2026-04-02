package com.superstore.inventory.dto;

import java.math.BigDecimal;

public record DealershipDashboardSummary(
    long totalVehicles,
    long availableVehicles,
    long soldVehicles,
    long inRepairVehicles,
    BigDecimal currentInventoryValue,
    BigDecimal monthSales,
    BigDecimal monthProfit,
    BigDecimal repairExposure
) {
}
