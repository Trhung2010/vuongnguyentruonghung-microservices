package com.example.assignmentservice.controller;

import com.example.assignmentservice.dto.*;
import com.example.assignmentservice.service.AssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final AssignmentService service;

    public AssignmentController(AssignmentService service) {
        this.service = service;
    }

    @GetMapping
    public List<AssignmentResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/search")
    public PageResponse<AssignmentResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.search(keyword, status, page, size);
    }

    @GetMapping("/{id}")
    public AssignmentResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/delivery/{deliveryId}")
    public AssignmentResponse getByDeliveryId(@PathVariable Long deliveryId) {
        return service.getByDeliveryId(deliveryId);
    }

    @PostMapping
    public ResponseEntity<AssignmentResponse> createOrAssign(@Valid @RequestBody AssignmentRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.createOrAssign(request));
    }

    @PatchMapping("/{id}/assign")
    public AssignmentResponse assignDriver(
            @PathVariable Long id,
            @Valid @RequestBody AssignDriverRequest request) {
        return service.assignDriverToExisting(id, request);
    }

    @PatchMapping("/{id}/status")
    public AssignmentResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody AssignmentStatusRequest request) {
        return service.updateStatus(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
