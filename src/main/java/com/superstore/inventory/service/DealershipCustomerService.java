package com.superstore.inventory.service;

import com.superstore.inventory.dto.CustomerForm;
import com.superstore.inventory.exception.ResourceNotFoundException;
import com.superstore.inventory.model.Customer;
import com.superstore.inventory.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class DealershipCustomerService {

    private final CustomerRepository customerRepository;

    public DealershipCustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    public List<Customer> search(String q) {
        if (q == null || q.isBlank()) {
            return customerRepository.findAll().stream().limit(12).toList();
        }
        return customerRepository.findTop10ByNameContainingIgnoreCaseOrPhoneContainingIgnoreCaseOrderByNameAsc(q, q);
    }

    public Customer getById(Long id) {
        return customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
    }

    public Customer create(CustomerForm form) {
        Customer customer = new Customer();
        customer.setCustomerCode("CUS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        customer.setName(form.name());
        customer.setPhone(form.phone());
        customer.setEmail(form.email());
        customer.setAddress(form.address());
        customer.setDriverLicenseNumber(form.driverLicenseNumber());
        customer.setPreferredMake(form.preferredMake());
        customer.setPreferredModel(form.preferredModel());
        customer.setNotes(form.notes());
        customer.setActive(true);
        return customerRepository.save(customer);
    }
}
