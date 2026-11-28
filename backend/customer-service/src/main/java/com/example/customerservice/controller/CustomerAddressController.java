package com.example.customerservice.controller;

import com.example.customerservice.dto.CustomerAddressRequest;
import com.example.customerservice.dto.CustomerAddressResponse;
import com.example.customerservice.service.CustomerAddressService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer-addresses")
public class CustomerAddressController {

    private final CustomerAddressService service;

    public CustomerAddressController(CustomerAddressService service) {
        this.service = service;
    }

    @GetMapping
    public List<CustomerAddressResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public CustomerAddressResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/customer/{customerId}")
    public List<CustomerAddressResponse> getByCustomerId(@PathVariable Long customerId) {
        return service.getByCustomerId(customerId);
    }

    @PostMapping
    public ResponseEntity<CustomerAddressResponse> create(@Valid @RequestBody CustomerAddressRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @PutMapping("/{id}")
    public CustomerAddressResponse update(@PathVariable Long id, @Valid @RequestBody CustomerAddressRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
