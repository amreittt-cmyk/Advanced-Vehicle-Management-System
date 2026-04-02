package com.superstore.inventory.dto;

import java.math.BigDecimal;
import java.util.List;

public record DealershipReportSummary(
    BigDecimal monthSales,
    BigDecimal monthProfit,
    BigDecimal monthRepairCost,
    BigDecimal averageVehicleMargin,
    List<String> topModels
) {
}
