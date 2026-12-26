package com.example.customerservice;

import com.example.customerservice.dto.CustomerRequest;
import com.example.customerservice.entity.Customer;
import com.example.customerservice.exception.BadRequestException;
import com.example.customerservice.repository.CustomerRepository;
import com.example.customerservice.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceApplicationTests {

    @Mock
    private CustomerRepository repository;

    @InjectMocks
    private CustomerService service;

    @Test
    void createCustomerRejectsDuplicatePhone() {
        when(repository.existsByPhone("0901234561")).thenReturn(true);
        CustomerRequest request = new CustomerRequest("Nguyen Van A", "0901234561", "a@gmail.com", "ACTIVE");
        assertThrows(BadRequestException.class, () -> service.create(request));
    }

    @Test
    void createCustomerSucceeds() {
        when(repository.existsByPhone("0909999888")).thenReturn(false);
        when(repository.save(any(Customer.class))).thenAnswer(inv -> {
            Customer c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        CustomerRequest request = new CustomerRequest("Nguyen Van B", "0909999888", "b@gmail.com", "ACTIVE");
        var response = service.create(request);
        assertEquals(10L, response.id());
        assertEquals("ACTIVE", response.status());
    }
}
