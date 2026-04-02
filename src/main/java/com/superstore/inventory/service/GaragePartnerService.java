package com.superstore.inventory.service;

import com.superstore.inventory.exception.ResourceNotFoundException;
import com.superstore.inventory.model.GaragePartner;
import com.superstore.inventory.repository.GaragePartnerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GaragePartnerService {

    private final GaragePartnerRepository garagePartnerRepository;

    public GaragePartnerService(GaragePartnerRepository garagePartnerRepository) {
        this.garagePartnerRepository = garagePartnerRepository;
    }

    public List<GaragePartner> findAll() {
        return garagePartnerRepository.findAll();
    }

    public GaragePartner getById(Long id) {
        return garagePartnerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Garage partner not found: " + id));
    }
}
