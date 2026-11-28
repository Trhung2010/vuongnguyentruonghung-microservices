package com.example.deliveryservice.controller;

import com.example.deliveryservice.dto.*;
import com.example.deliveryservice.service.DeliveryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService service;

    public DeliveryController(DeliveryService service) {
        this.service = service;
    }

    @GetMapping
    public List<DeliveryResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public DeliveryResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/tracking/{trackingCode}")
    public DeliveryResponse getByTrackingCode(@PathVariable String trackingCode) {
        return service.getByTrackingCode(trackingCode);
    }

    @GetMapping("/customer/{customerId}")
    public List<DeliveryResponse> getByCustomerId(@PathVariable Long customerId) {
        return service.getByCustomerId(customerId);
    }

    // API kiem tra giao tiep dong bo qua RestClient toi Customer Service
    @GetMapping("/customer-check/{customerId}")
    public CustomerResponse checkCustomer(@PathVariable Long customerId) {
        return service.getCustomerInfo(customerId);
    }

    @PostMapping
    public ResponseEntity<DeliveryResponse> createDelivery(@Valid @RequestBody DeliveryRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.createDelivery(request));
    }

    @PutMapping("/{id}")
    public DeliveryResponse updateDelivery(@PathVariable Long id, @Valid @RequestBody DeliveryRequest request) {
        return service.updateDelivery(id, request);
    }

    @PatchMapping("/{id}/status")
    public DeliveryResponse updateStatus(@PathVariable Long id, @Valid @RequestBody DeliveryStatusRequest request) {
        return service.updateStatus(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
