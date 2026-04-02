package com.dealership.vehicle.model;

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

@Entity
@Table(name = "vehicles", indexes = {
    @Index(name = "idx_vehicle_stock", columnList = "stockNumber"),
    @Index(name = "idx_vehicle_vin", columnList = "vin"),
    @Index(name = "idx_vehicle_make_model", columnList = "make,model"),
    @Index(name = "idx_vehicle_status", columnList = "status")
})
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String stockNumber;

    @Column(nullable = false, unique = true, length = 40)
    private String vin;

    @Column(nullable = false)
    private Integer year;

    @Column(nullable = false, length = 80)
    private String make;

    @Column(nullable = false, length = 80)
    private String model;

    @Column(length = 80)
    private String trimLevel;

    @Column(length = 40)
    private String bodyType;

    @Column(length = 40)
    private String color;

    @Column(length = 30)
    private String fuelType;

    @Column(length = 40)
    private String transmission;

    @Column(length = 40)
    private String drivetrain;

    @Column(length = 40)
    private String engine;

    @Column(nullable = false)
    private Integer mileage;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal acquisitionCost;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal showroomPrice;

    @Column(length = 120)
    private String imageUrl;

    @Column(columnDefinition = "LONGTEXT")
    private String imageGalleryJson;

    @Column(length = 255)
    private String featuresSummary;

    @Column(columnDefinition = "LONGTEXT")
    private String featuresDetail;

    @Column(length = 255)
    private String warrantyNotes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private VehicleStatus status = VehicleStatus.AVAILABLE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manufacturer_garage_id")
    private GaragePartner preferredGarage;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStockNumber() {
        return stockNumber;
    }

    public void setStockNumber(String stockNumber) {
        this.stockNumber = stockNumber;
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public String getMake() {
        return make;
    }

    public void setMake(String make) {
        this.make = make;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getTrimLevel() {
        return trimLevel;
    }

    public void setTrimLevel(String trimLevel) {
        this.trimLevel = trimLevel;
    }

    public String getBodyType() {
        return bodyType;
    }

    public void setBodyType(String bodyType) {
        this.bodyType = bodyType;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public String getTransmission() {
        return transmission;
    }

    public void setTransmission(String transmission) {
        this.transmission = transmission;
    }

    public String getDrivetrain() {
        return drivetrain;
    }

    public void setDrivetrain(String drivetrain) {
        this.drivetrain = drivetrain;
    }

    public String getEngine() {
        return engine;
    }

    public void setEngine(String engine) {
        this.engine = engine;
    }

    public Integer getMileage() {
        return mileage;
    }

    public void setMileage(Integer mileage) {
        this.mileage = mileage;
    }

    public BigDecimal getAcquisitionCost() {
        return acquisitionCost;
    }

    public void setAcquisitionCost(BigDecimal acquisitionCost) {
        this.acquisitionCost = acquisitionCost;
    }

    public BigDecimal getShowroomPrice() {
        return showroomPrice;
    }

    public void setShowroomPrice(BigDecimal showroomPrice) {
        this.showroomPrice = showroomPrice;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getImageGalleryJson() {
        return imageGalleryJson;
    }

    public void setImageGalleryJson(String imageGalleryJson) {
        this.imageGalleryJson = imageGalleryJson;
    }

    public String getFeaturesSummary() {
        return featuresSummary;
    }

    public void setFeaturesSummary(String featuresSummary) {
        this.featuresSummary = featuresSummary;
    }

    public String getFeaturesDetail() {
        return featuresDetail;
    }

    public void setFeaturesDetail(String featuresDetail) {
        this.featuresDetail = featuresDetail;
    }

    public String getWarrantyNotes() {
        return warrantyNotes;
    }

    public void setWarrantyNotes(String warrantyNotes) {
        this.warrantyNotes = warrantyNotes;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void setStatus(VehicleStatus status) {
        this.status = status;
    }

    public GaragePartner getPreferredGarage() {
        return preferredGarage;
    }

    public void setPreferredGarage(GaragePartner preferredGarage) {
        this.preferredGarage = preferredGarage;
    }
}


