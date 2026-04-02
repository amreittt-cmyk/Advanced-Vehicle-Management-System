package com.superstore.inventory.repository;

import com.superstore.inventory.model.Vehicle;
import com.superstore.inventory.model.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByMakeContainingIgnoreCaseOrModelContainingIgnoreCaseOrStockNumberContainingIgnoreCase(String make, String model, String stockNumber);

    List<Vehicle> findByStatus(VehicleStatus status);

    Optional<Vehicle> findByStockNumber(String stockNumber);
}
