package com.dealership.vehicle.repository;

import com.dealership.vehicle.model.RepairOrder;
import com.dealership.vehicle.model.RepairStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RepairOrderRepository extends JpaRepository<RepairOrder, Long> {

    List<RepairOrder> findTop10ByOrderBySentToGarageAtDesc();

    List<RepairOrder> findByStatus(RepairStatus status);
}


