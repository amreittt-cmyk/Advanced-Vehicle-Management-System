package com.superstore.inventory.repository;

import com.superstore.inventory.model.RepairOrder;
import com.superstore.inventory.model.RepairStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RepairOrderRepository extends JpaRepository<RepairOrder, Long> {

    List<RepairOrder> findTop10ByOrderBySentToGarageAtDesc();

    List<RepairOrder> findByStatus(RepairStatus status);
}
