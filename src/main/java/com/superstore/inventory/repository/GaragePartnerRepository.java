package com.superstore.inventory.repository;

import com.superstore.inventory.model.GaragePartner;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GaragePartnerRepository extends JpaRepository<GaragePartner, Long> {
}
