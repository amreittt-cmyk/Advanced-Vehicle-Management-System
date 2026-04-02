package com.superstore.inventory.service;

import com.superstore.inventory.dto.RepairOrderForm;
import com.superstore.inventory.exception.ResourceNotFoundException;
import com.superstore.inventory.model.RepairOrder;
import com.superstore.inventory.model.RepairStatus;
import com.superstore.inventory.model.VehicleStatus;
import com.superstore.inventory.repository.RepairOrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class RepairOrderService {

    private final RepairOrderRepository repairOrderRepository;
    private final VehicleCatalogService vehicleCatalogService;
    private final GaragePartnerService garagePartnerService;

    public RepairOrderService(RepairOrderRepository repairOrderRepository,
                              VehicleCatalogService vehicleCatalogService,
                              GaragePartnerService garagePartnerService) {
        this.repairOrderRepository = repairOrderRepository;
        this.vehicleCatalogService = vehicleCatalogService;
        this.garagePartnerService = garagePartnerService;
    }

    public List<RepairOrder> findRecent() {
        return repairOrderRepository.findTop10ByOrderBySentToGarageAtDesc();
    }

    public List<RepairOrder> findAll() {
        return repairOrderRepository.findAll();
    }

    public RepairOrder getById(Long id) {
        return repairOrderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Repair order not found: " + id));
    }

    public RepairOrder create(RepairOrderForm form) {
        RepairOrder order = new RepairOrder();
        order.setRepairCode("RO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        apply(order, form);
        return repairOrderRepository.save(order);
    }

    public RepairOrder update(Long id, RepairOrderForm form) {
        RepairOrder order = getById(id);
        apply(order, form);
        return repairOrderRepository.save(order);
    }

    private void apply(RepairOrder order, RepairOrderForm form) {
        var vehicle = vehicleCatalogService.getById(form.vehicleId());
        order.setVehicle(vehicle);
        order.setGaragePartner(garagePartnerService.getById(form.garagePartnerId()));
        order.setIssueReported(form.issueReported());
        order.setInspectionResults(form.inspectionResults());
        order.setSentToGarageAt(form.sentToGarageAt());
        order.setExpectedReturnAt(form.expectedReturnAt());
        order.setReturnedToShowroomAt(form.returnedToShowroomAt());
        order.setCpMaintenanceCost(form.cpMaintenanceCost() == null ? BigDecimal.ZERO : form.cpMaintenanceCost());
        order.setSpMaintenanceCost(form.spMaintenanceCost() == null ? BigDecimal.ZERO : form.spMaintenanceCost());
        order.setTotalRepairCost(form.totalRepairCost() == null ? BigDecimal.ZERO : form.totalRepairCost());
        order.setStatus(form.status());

        vehicle.setStatus(form.status() == RepairStatus.RETURNED_TO_SHOWROOM ? VehicleStatus.AVAILABLE : VehicleStatus.IN_REPAIR);
        if (form.returnedToShowroomAt() == null && form.status() == RepairStatus.RETURNED_TO_SHOWROOM) {
            order.setReturnedToShowroomAt(LocalDateTime.now());
        }
    }
}
