package com.customer;

import com.customer.dto.CustomerDTO;
import com.customer.model.Customer;
import com.customer.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.time.LocalDate;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class CustomerServiceTest {
    
    @Autowired
    private CustomerService customerService;
    
    @Test
    public void testCreateCustomer() {
        CustomerDTO dto = new CustomerDTO();
        dto.setName("Test Customer");
        dto.setDateOfBirth(LocalDate.of(1990, 1, 1));
        dto.setNicNumber("TEST123456");
        dto.setMobileNumbers(new ArrayList<>());
        
        Customer customer = customerService.createCustomer(dto);
        
        assertNotNull(customer.getId());
        assertEquals("Test Customer", customer.getName());
        assertEquals("TEST123456", customer.getNicNumber());
    }
}