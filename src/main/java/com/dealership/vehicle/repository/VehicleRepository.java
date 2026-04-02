package com.dealership.vehicle.repository;

import com.dealership.vehicle.model.Vehicle;
import com.dealership.vehicle.model.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByMakeContainingIgnoreCaseOrModelContainingIgnoreCaseOrStockNumberContainingIgnoreCase(String make, String model, String stockNumber);

    List<Vehicle> findByStatus(VehicleStatus status);

    Optional<Vehicle> findByStockNumber(String stockNumber);
}


