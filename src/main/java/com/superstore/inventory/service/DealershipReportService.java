package com.superstore.inventory.service;

import com.superstore.inventory.dto.DealershipDashboardSummary;
import com.superstore.inventory.dto.DealershipReportSummary;
import com.superstore.inventory.model.Vehicle;
import com.superstore.inventory.model.VehicleSale;
import com.superstore.inventory.model.VehicleStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DealershipReportService {

    private final VehicleCatalogService vehicleCatalogService;
    private final VehicleSalesService vehicleSalesService;
    private final RepairOrderService repairOrderService;

    public DealershipReportService(VehicleCatalogService vehicleCatalogService,
                                   VehicleSalesService vehicleSalesService,
                                   RepairOrderService repairOrderService) {
        this.vehicleCatalogService = vehicleCatalogService;
        this.vehicleSalesService = vehicleSalesService;
        this.repairOrderService = repairOrderService;
    }

    public DealershipDashboardSummary getDashboardSummary() {
        List<Vehicle> vehicles = vehicleCatalogService.findAll(null);
        List<VehicleSale> monthSales = getCurrentMonthSales();
        BigDecimal monthProfit = monthSales.stream().map(VehicleSale::getProfitAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal monthSalesTotal = monthSales.stream().map(VehicleSale::getSaleAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal inventoryValue = vehicles.stream().map(Vehicle::getAcquisitionCost).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal repairExposure = repairOrderService.findAll().stream()
            .map(order -> order.getTotalRepairCost() == null ? BigDecimal.ZERO : order.getTotalRepairCost())
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DealershipDashboardSummary(
            vehicles.size(),
            vehicles.stream().filter(v -> v.getStatus() == VehicleStatus.AVAILABLE).count(),
            vehicles.stream().filter(v -> v.getStatus() == VehicleStatus.SOLD).count(),
            vehicles.stream().filter(v -> v.getStatus() == VehicleStatus.IN_REPAIR).count(),
            inventoryValue,
            monthSalesTotal,
            monthProfit,
            repairExposure
        );
    }

    public DealershipReportSummary getReportSummary() {
        List<VehicleSale> monthSales = getCurrentMonthSales();
        BigDecimal monthSalesTotal = monthSales.stream().map(VehicleSale::getSaleAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal monthProfit = monthSales.stream().map(VehicleSale::getProfitAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal repairCost = repairOrderService.findAll().stream()
            .map(order -> order.getTotalRepairCost() == null ? BigDecimal.ZERO : order.getTotalRepairCost())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal averageMargin = monthSales.isEmpty()
            ? BigDecimal.ZERO
            : monthProfit.divide(BigDecimal.valueOf(monthSales.size()), 2, RoundingMode.HALF_UP);

        Map<String, Long> modelCounts = vehicleSalesService.findAll().stream()
            .collect(Collectors.groupingBy(sale -> sale.getVehicle().getMake() + " " + sale.getVehicle().getModel(), Collectors.counting()));

        return new DealershipReportSummary(
            monthSalesTotal,
            monthProfit,
            repairCost,
            averageMargin,
            modelCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(5)
                .map(Map.Entry::getKey)
                .toList()
        );
    }

    public List<Vehicle> getDisplayVehicles() {
        return vehicleCatalogService.findByStatus(VehicleStatus.AVAILABLE).stream().limit(12).toList();
    }

    private List<VehicleSale> getCurrentMonthSales() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay().minusSeconds(1);
        return vehicleSalesService.findAll().stream()
            .filter(sale -> !sale.getSoldAt().isBefore(start) && !sale.getSoldAt().isAfter(end))
            .toList();
    }
}
