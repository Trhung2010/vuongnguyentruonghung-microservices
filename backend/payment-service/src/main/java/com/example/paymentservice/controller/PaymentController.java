package com.example.paymentservice.controller;

import com.example.paymentservice.dto.PageResponse;
import com.example.paymentservice.dto.PaymentConfirmRequest;
import com.example.paymentservice.dto.PaymentRequest;
import com.example.paymentservice.dto.PaymentResponse;
import com.example.paymentservice.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @GetMapping
    public List<PaymentResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/search")
    public PageResponse<PaymentResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.search(keyword, status, page, size);
    }

    @GetMapping("/{id}")
    public PaymentResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/delivery/{deliveryId}")
    public PaymentResponse getByDeliveryId(@PathVariable Long deliveryId) {
        return service.getByDeliveryId(deliveryId);
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> create(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @PatchMapping("/{id}/pay")
    public PaymentResponse confirmPaid(
            @PathVariable Long id,
            @Valid @RequestBody PaymentConfirmRequest request) {
        return service.confirmPaid(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
