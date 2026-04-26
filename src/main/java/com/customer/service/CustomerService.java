package com.customer.service;

import com.customer.dto.CustomerDTO;
import com.customer.model.*;
import com.customer.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CustomerService {
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private CityRepository cityRepository;
    
    @Autowired
    private CountryRepository countryRepository;
    
    // Create single customer
    @Transactional
    public Customer createCustomer(CustomerDTO customerDTO) {
        // Check if NIC already exists
        if (customerRepository.existsByNicNumber(customerDTO.getNicNumber())) {
            throw new RuntimeException("NIC number already exists: " + customerDTO.getNicNumber());
        }
        
        Customer customer = new Customer();
        customer.setName(customerDTO.getName());
        customer.setDateOfBirth(customerDTO.getDateOfBirth());
        customer.setNicNumber(customerDTO.getNicNumber());
        customer.setCreatedDate(LocalDate.now());
        customer.setMobileNumbers(customerDTO.getMobileNumbers() != null ? customerDTO.getMobileNumbers() : new ArrayList<>());
        
        // Save customer first
        Customer savedCustomer = customerRepository.save(customer);
        
        // Add addresses
        if (customerDTO.getAddresses() != null) {
            for (CustomerDTO.AddressDTO addrDTO : customerDTO.getAddresses()) {
                Address address = new Address();
                address.setAddressLine1(addrDTO.getAddressLine1());
                address.setAddressLine2(addrDTO.getAddressLine2());
                address.setCustomer(savedCustomer);
                
                // Find or create city
                City city = findOrCreateCity(addrDTO.getCityName(), addrDTO.getCountryName());
                address.setCity(city);
                
                savedCustomer.getAddresses().add(address);
            }
        }
        
        // Add family members
        if (customerDTO.getFamilyMemberIds() != null) {
            List<Customer> familyMembers = customerRepository.findAllById(customerDTO.getFamilyMemberIds());
            savedCustomer.getFamilyMembers().addAll(familyMembers);
        }
        
        return customerRepository.save(savedCustomer);
    }
    
    // Update customer
    @Transactional
    public Customer updateCustomer(Long id, CustomerDTO customerDTO) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        
        customer.setName(customerDTO.getName());
        customer.setDateOfBirth(customerDTO.getDateOfBirth());
        if (customerDTO.getMobileNumbers() != null) {
            customer.setMobileNumbers(customerDTO.getMobileNumbers());
        }
        
        return customerRepository.save(customer);
    }
    
    // Get customer by ID
    public Customer getCustomer(Long id) {
        return customerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
    }
    
    // Get all customers (for table view)
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
    
    // Helper method to find or create city and country
    private City findOrCreateCity(String cityName, String countryName) {
        // Try to find existing city
        Optional<City> existingCity = cityRepository.findByName(cityName);
        if (existingCity.isPresent()) {
            return existingCity.get();
        }
        
        // Find or create country
        Country country = countryRepository.findByName(countryName)
            .orElseGet(() -> {
                Country newCountry = new Country(countryName);
                return countryRepository.save(newCountry);
            });
        
        // Create new city
        City newCity = new City(cityName, country);
        return cityRepository.save(newCity);
    }
}