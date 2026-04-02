package com.dealership.vehicle.repository;

import com.dealership.vehicle.model.VehicleSale;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface VehicleSaleRepository extends JpaRepository<VehicleSale, Long> {

    List<VehicleSale> findTop10ByOrderBySoldAtDesc();

    List<VehicleSale> findBySoldAtBetween(LocalDateTime start, LocalDateTime end);
}


