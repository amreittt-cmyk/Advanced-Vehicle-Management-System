package com.superstore.inventory.service;

import com.superstore.inventory.dto.VehicleSaleForm;
import com.superstore.inventory.exception.ResourceNotFoundException;
import com.superstore.inventory.model.SalePaymentMode;
import com.superstore.inventory.model.VehicleSale;
import com.superstore.inventory.model.VehicleStatus;
import com.superstore.inventory.repository.VehicleSaleRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class VehicleSalesService {

    private final VehicleSaleRepository vehicleSaleRepository;
    private final VehicleCatalogService vehicleCatalogService;
    private final DealershipCustomerService dealershipCustomerService;
    private final RepairOrderService repairOrderService;

    public VehicleSalesService(VehicleSaleRepository vehicleSaleRepository,
                               VehicleCatalogService vehicleCatalogService,
                               DealershipCustomerService dealershipCustomerService,
                               RepairOrderService repairOrderService) {
        this.vehicleSaleRepository = vehicleSaleRepository;
        this.vehicleCatalogService = vehicleCatalogService;
        this.dealershipCustomerService = dealershipCustomerService;
        this.repairOrderService = repairOrderService;
    }

    public List<VehicleSale> findRecent() {
        return vehicleSaleRepository.findTop10ByOrderBySoldAtDesc();
    }

    public List<VehicleSale> findAll() {
        return vehicleSaleRepository.findAll();
    }

    public VehicleSale getById(Long id) {
        return vehicleSaleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle sale not found: " + id));
    }

    public VehicleSale create(VehicleSaleForm form) {
        var vehicle = vehicleCatalogService.getById(form.vehicleId());
        var customer = dealershipCustomerService.getById(form.customerId());
        VehicleSale sale = new VehicleSale();
        sale.setDispatchSlipNumber("DSP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        sale.setVehicle(vehicle);
        sale.setCustomer(customer);
        sale.setSoldAt(LocalDateTime.now());
        sale.setSaleAmount(form.saleAmount());
        sale.setPaymentMode(form.paymentMode());
        sale.setPaidInFull(form.paidInFull());
        sale.setOwnershipPaperworkPending(form.ownershipPaperworkPending());
        sale.setFinanceProvider(form.financeProvider());
        sale.setDownPayment(defaultMoney(form.downPayment()));
        sale.setFinancedAmount(defaultMoney(form.financedAmount()));
        sale.setSalesExecutive(form.salesExecutive());
        sale.setRemarks(form.remarks());

        BigDecimal maintenance = repairOrderService.findAll().stream()
            .filter(order -> order.getVehicle().getId().equals(vehicle.getId()))
            .map(order -> order.getTotalRepairCost() == null ? BigDecimal.ZERO : order.getTotalRepairCost())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        sale.setMaintenanceCost(maintenance);
        sale.setProfitAmount(form.saleAmount().subtract(vehicle.getAcquisitionCost()).subtract(maintenance).abs());

        vehicle.setStatus(form.ownershipPaperworkPending() ? VehicleStatus.READY_FOR_DISPATCH : VehicleStatus.SOLD);
        if (form.paymentMode() == SalePaymentMode.PARTIAL_PAYMENT_PENDING_PAPERWORK) {
            vehicle.setStatus(VehicleStatus.READY_FOR_DISPATCH);
        }
        return vehicleSaleRepository.save(sale);
    }

    private BigDecimal defaultMoney(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
