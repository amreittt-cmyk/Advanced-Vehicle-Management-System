package com.dealership.vehicle.service;

import com.dealership.vehicle.dto.VehicleForm;
import com.dealership.vehicle.exception.ResourceNotFoundException;
import com.dealership.vehicle.model.Vehicle;
import com.dealership.vehicle.model.VehicleStatus;
import com.dealership.vehicle.repository.GaragePartnerRepository;
import com.dealership.vehicle.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehicleCatalogService {

    private final VehicleRepository vehicleRepository;
    private final GaragePartnerRepository garagePartnerRepository;

    public VehicleCatalogService(VehicleRepository vehicleRepository, GaragePartnerRepository garagePartnerRepository) {
        this.vehicleRepository = vehicleRepository;
        this.garagePartnerRepository = garagePartnerRepository;
    }

    public List<Vehicle> findAll(String q) {
        if (q == null || q.isBlank()) {
            return vehicleRepository.findAll();
        }
        return vehicleRepository.findByMakeContainingIgnoreCaseOrModelContainingIgnoreCaseOrStockNumberContainingIgnoreCase(q, q, q);
    }

    public List<Vehicle> findByStatus(VehicleStatus status) {
        return vehicleRepository.findByStatus(status);
    }

    public Vehicle getById(Long id) {
        return vehicleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + id));
    }

    public Vehicle create(VehicleForm form) {
        Vehicle vehicle = new Vehicle();
        apply(vehicle, form);
        return vehicleRepository.save(vehicle);
    }

    public Vehicle update(Long id, VehicleForm form) {
        Vehicle vehicle = getById(id);
        apply(vehicle, form);
        return vehicleRepository.save(vehicle);
    }

    private void apply(Vehicle vehicle, VehicleForm form) {
        vehicle.setStockNumber(form.stockNumber());
        vehicle.setVin(form.vin());
        vehicle.setYear(form.year());
        vehicle.setMake(form.make());
        vehicle.setModel(form.model());
        vehicle.setTrimLevel(form.trimLevel());
        vehicle.setBodyType(form.bodyType());
        vehicle.setColor(form.color());
        vehicle.setFuelType(form.fuelType());
        vehicle.setTransmission(form.transmission());
        vehicle.setDrivetrain(form.drivetrain());
        vehicle.setEngine(form.engine());
        vehicle.setMileage(form.mileage());
        vehicle.setAcquisitionCost(form.acquisitionCost());
        vehicle.setShowroomPrice(form.showroomPrice());
        vehicle.setImageUrl(form.imageUrl());
        vehicle.setImageGalleryJson(form.imageGalleryJson());
        vehicle.setFeaturesSummary(form.featuresSummary());
        vehicle.setFeaturesDetail(form.featuresDetail());
        vehicle.setWarrantyNotes(form.warrantyNotes());
        vehicle.setStatus(form.status());
        vehicle.setPreferredGarage(form.preferredGarageId() == null ? null : garagePartnerRepository.findById(form.preferredGarageId()).orElse(null));
    }
}


