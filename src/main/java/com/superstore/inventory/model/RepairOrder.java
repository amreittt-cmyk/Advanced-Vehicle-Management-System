package com.superstore.inventory.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "repair_orders", indexes = {
    @Index(name = "idx_repair_status", columnList = "status"),
    @Index(name = "idx_repair_expected_return", columnList = "expectedReturnAt")
})
public class RepairOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String repairCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "garage_partner_id", nullable = false)
    private GaragePartner garagePartner;

    @Column(length = 255)
    private String issueReported;

    @Column(columnDefinition = "LONGTEXT")
    private String inspectionResults;

    @Column(nullable = false)
    private LocalDateTime sentToGarageAt;

    @Column
    private LocalDateTime expectedReturnAt;

    @Column
    private LocalDateTime returnedToShowroomAt;

    @Column(precision = 12, scale = 2)
    private BigDecimal cpMaintenanceCost;

    @Column(precision = 12, scale = 2)
    private BigDecimal spMaintenanceCost;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalRepairCost;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RepairStatus status = RepairStatus.PENDING_INSPECTION;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRepairCode() {
        return repairCode;
    }

    public void setRepairCode(String repairCode) {
        this.repairCode = repairCode;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public GaragePartner getGaragePartner() {
        return garagePartner;
    }

    public void setGaragePartner(GaragePartner garagePartner) {
        this.garagePartner = garagePartner;
    }

    public String getIssueReported() {
        return issueReported;
    }

    public void setIssueReported(String issueReported) {
        this.issueReported = issueReported;
    }

    public String getInspectionResults() {
        return inspectionResults;
    }

    public void setInspectionResults(String inspectionResults) {
        this.inspectionResults = inspectionResults;
    }

    public LocalDateTime getSentToGarageAt() {
        return sentToGarageAt;
    }

    public void setSentToGarageAt(LocalDateTime sentToGarageAt) {
        this.sentToGarageAt = sentToGarageAt;
    }

    public LocalDateTime getExpectedReturnAt() {
        return expectedReturnAt;
    }

    public void setExpectedReturnAt(LocalDateTime expectedReturnAt) {
        this.expectedReturnAt = expectedReturnAt;
    }

    public LocalDateTime getReturnedToShowroomAt() {
        return returnedToShowroomAt;
    }

    public void setReturnedToShowroomAt(LocalDateTime returnedToShowroomAt) {
        this.returnedToShowroomAt = returnedToShowroomAt;
    }

    public BigDecimal getCpMaintenanceCost() {
        return cpMaintenanceCost;
    }

    public void setCpMaintenanceCost(BigDecimal cpMaintenanceCost) {
        this.cpMaintenanceCost = cpMaintenanceCost;
    }

    public BigDecimal getSpMaintenanceCost() {
        return spMaintenanceCost;
    }

    public void setSpMaintenanceCost(BigDecimal spMaintenanceCost) {
        this.spMaintenanceCost = spMaintenanceCost;
    }

    public BigDecimal getTotalRepairCost() {
        return totalRepairCost;
    }

    public void setTotalRepairCost(BigDecimal totalRepairCost) {
        this.totalRepairCost = totalRepairCost;
    }

    public RepairStatus getStatus() {
        return status;
    }

    public void setStatus(RepairStatus status) {
        this.status = status;
    }
}
