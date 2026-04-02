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
@Table(name = "vehicle_sales", indexes = {
    @Index(name = "idx_vehicle_sale_date", columnList = "soldAt"),
    @Index(name = "idx_vehicle_sale_dispatch", columnList = "dispatchSlipNumber")
})
public class VehicleSale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String dispatchSlipNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false)
    private LocalDateTime soldAt;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal saleAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal maintenanceCost;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal profitAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private SalePaymentMode paymentMode;

    @Column(nullable = false)
    private Boolean paidInFull;

    @Column(nullable = false)
    private Boolean ownershipPaperworkPending;

    @Column(length = 120)
    private String financeProvider;

    @Column(precision = 12, scale = 2)
    private BigDecimal downPayment;

    @Column(precision = 12, scale = 2)
    private BigDecimal financedAmount;

    @Column(length = 120)
    private String salesExecutive;

    @Column(length = 255)
    private String remarks;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDispatchSlipNumber() {
        return dispatchSlipNumber;
    }

    public void setDispatchSlipNumber(String dispatchSlipNumber) {
        this.dispatchSlipNumber = dispatchSlipNumber;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public LocalDateTime getSoldAt() {
        return soldAt;
    }

    public void setSoldAt(LocalDateTime soldAt) {
        this.soldAt = soldAt;
    }

    public BigDecimal getSaleAmount() {
        return saleAmount;
    }

    public void setSaleAmount(BigDecimal saleAmount) {
        this.saleAmount = saleAmount;
    }

    public BigDecimal getMaintenanceCost() {
        return maintenanceCost;
    }

    public void setMaintenanceCost(BigDecimal maintenanceCost) {
        this.maintenanceCost = maintenanceCost;
    }

    public BigDecimal getProfitAmount() {
        return profitAmount;
    }

    public void setProfitAmount(BigDecimal profitAmount) {
        this.profitAmount = profitAmount;
    }

    public SalePaymentMode getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(SalePaymentMode paymentMode) {
        this.paymentMode = paymentMode;
    }

    public Boolean getPaidInFull() {
        return paidInFull;
    }

    public void setPaidInFull(Boolean paidInFull) {
        this.paidInFull = paidInFull;
    }

    public Boolean getOwnershipPaperworkPending() {
        return ownershipPaperworkPending;
    }

    public void setOwnershipPaperworkPending(Boolean ownershipPaperworkPending) {
        this.ownershipPaperworkPending = ownershipPaperworkPending;
    }

    public String getFinanceProvider() {
        return financeProvider;
    }

    public void setFinanceProvider(String financeProvider) {
        this.financeProvider = financeProvider;
    }

    public BigDecimal getDownPayment() {
        return downPayment;
    }

    public void setDownPayment(BigDecimal downPayment) {
        this.downPayment = downPayment;
    }

    public BigDecimal getFinancedAmount() {
        return financedAmount;
    }

    public void setFinancedAmount(BigDecimal financedAmount) {
        this.financedAmount = financedAmount;
    }

    public String getSalesExecutive() {
        return salesExecutive;
    }

    public void setSalesExecutive(String salesExecutive) {
        this.salesExecutive = salesExecutive;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
