package com.example.deliveryservice.controller;

import com.example.deliveryservice.dto.*;
import com.example.deliveryservice.scheduler.DeliveryReminderScheduler;
import com.example.deliveryservice.service.DeliveryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService service;
    private final DeliveryReminderScheduler reminderScheduler;

    public DeliveryController(DeliveryService service, DeliveryReminderScheduler reminderScheduler) {
        this.service = service;
        this.reminderScheduler = reminderScheduler;
    }

    @GetMapping
    public List<DeliveryResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/search")
    public PageResponse<DeliveryResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.search(keyword, status, page, size);
    }

    @PostMapping("/scheduler/run")
    public Map<String, Object> triggerReminderScheduler() {
        int count = reminderScheduler.checkPendingDeliveries();
        return Map.of(
                "message", "Đã chạy kiểm tra đơn hàng PENDING và gửi nhắc nhở qua RabbitMQ",
                "pendingCount", count
        );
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
