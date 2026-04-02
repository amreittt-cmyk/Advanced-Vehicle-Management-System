package com.dealership.vehicle.repository;

import com.dealership.vehicle.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findTop10ByNameContainingIgnoreCaseOrPhoneContainingIgnoreCaseOrderByNameAsc(String name, String phone);
}


