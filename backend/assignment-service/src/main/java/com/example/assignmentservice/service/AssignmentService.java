package com.example.assignmentservice.service;

import com.example.assignmentservice.client.DeliveryClient;
import com.example.assignmentservice.client.DriverClient;
import com.example.assignmentservice.dto.*;
import com.example.assignmentservice.entity.DeliveryAssignment;
import com.example.assignmentservice.exception.BadRequestException;
import com.example.assignmentservice.exception.ResourceNotFoundException;
import com.example.assignmentservice.messaging.AssignmentEventProducer;
import com.example.assignmentservice.repository.DeliveryAssignmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AssignmentService {

    private static final Logger log = LoggerFactory.getLogger(AssignmentService.class);

    private final DeliveryAssignmentRepository repository;
    private final DeliveryClient deliveryClient;
    private final DriverClient driverClient;
    private final AssignmentEventProducer eventProducer;

    public AssignmentService(
            DeliveryAssignmentRepository repository,
            DeliveryClient deliveryClient,
            DriverClient driverClient,
            AssignmentEventProducer eventProducer) {
        this.repository = repository;
        this.deliveryClient = deliveryClient;
        this.driverClient = driverClient;
        this.eventProducer = eventProducer;
    }

    private AssignmentResponse toResponse(DeliveryAssignment a) {
        return new AssignmentResponse(
                a.getId(),
                a.getDeliveryId(),
                a.getTrackingCode(),
                a.getDriverId(),
                a.getDriverName(),
                a.getDriverPhone(),
                a.getVehiclePlate(),
                a.getPickupAddress(),
                a.getDeliveryAddress(),
                a.getStatus(),
                a.getNote(),
                a.getAssignedAt(),
                a.getUpdatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<AssignmentResponse> getAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "updatedAt"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<AssignmentResponse> search(String keyword, String status, int page, int size) {
        Page<DeliveryAssignment> result = repository.search(
                keyword != null ? keyword.trim() : null,
                status != null ? status.trim() : null,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(Sort.Direction.DESC, "updatedAt"))
        );
        return new PageResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public AssignmentResponse getById(Long id) {
        DeliveryAssignment assignment = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu phân công với ID: " + id));
        return toResponse(assignment);
    }

    @Transactional(readOnly = true)
    public AssignmentResponse getByDeliveryId(Long deliveryId) {
        DeliveryAssignment assignment = repository.findByDeliveryId(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Chưa có phiếu phân công cho đơn giao hàng ID: " + deliveryId));
        return toResponse(assignment);
    }

    @Transactional
    public AssignmentResponse createOrAssign(AssignmentRequest request) {
        // 1. Kiem tra don giao hang qua RestClient
        DeliveryResponse delivery = deliveryClient.getById(request.deliveryId());
        if (delivery == null) {
            throw new ResourceNotFoundException("Không tìm thấy đơn giao hàng với ID: " + request.deliveryId());
        }
        if ("DELIVERED".equalsIgnoreCase(delivery.status()) || "CANCELLED".equalsIgnoreCase(delivery.status())) {
            throw new BadRequestException("Không thể phân công đơn giao hàng đang ở trạng thái: " + delivery.status());
        }

        // 2. Kiem tra tai xe qua RestClient
        DriverResponse driver = validateAvailableDriver(request.driverId());

        DeliveryAssignment assignment = repository.findByDeliveryId(request.deliveryId())
                .orElseGet(DeliveryAssignment::new);

        Long previousDriverId = assignment.getDriverId();
        assignment.setDeliveryId(delivery.id());
        assignment.setTrackingCode(delivery.trackingCode());
        assignment.setPickupAddress(delivery.pickupAddress());
        assignment.setDeliveryAddress(delivery.deliveryAddress());
        assignment.setDriverId(driver.id());
        assignment.setDriverName(driver.fullName());
        assignment.setDriverPhone(driver.phone());
        assignment.setVehiclePlate(driver.vehiclePlate());
        assignment.setStatus("ASSIGNED");
        assignment.setAssignedAt(LocalDateTime.now());
        if (request.note() != null && !request.note().isBlank()) {
            assignment.setNote(request.note().trim());
        }

        DeliveryAssignment saved = repository.save(assignment);

        // 3. Cap nhat trang thai tai xe sang BUSY (va giai phong tai xe cu neu doi tai xe)
        if (previousDriverId != null && !previousDriverId.equals(driver.id())) {
            updateDriverStatusSafely(previousDriverId, "AVAILABLE");
        }
        updateDriverStatusSafely(driver.id(), "BUSY");

        // 4. Phat su kien RabbitMQ thong bao cho Delivery Service
        publishAssignedEvent(saved);

        log.info("Assigned deliveryId={} to driverId={} ({})", saved.getDeliveryId(), driver.id(), driver.fullName());
        return toResponse(saved);
    }

    @Transactional
    public AssignmentResponse assignDriverToExisting(Long assignmentId, AssignDriverRequest request) {
        DeliveryAssignment assignment = repository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu phân công với ID: " + assignmentId));

        if ("COMPLETED".equalsIgnoreCase(assignment.getStatus()) || "CANCELLED".equalsIgnoreCase(assignment.getStatus())) {
            throw new BadRequestException("Không thể phân công lại phiếu đã kết thúc hoặc đã hủy");
        }

        DriverResponse driver = validateAvailableDriver(request.driverId());
        Long previousDriverId = assignment.getDriverId();

        assignment.setDriverId(driver.id());
        assignment.setDriverName(driver.fullName());
        assignment.setDriverPhone(driver.phone());
        assignment.setVehiclePlate(driver.vehiclePlate());
        assignment.setStatus("ASSIGNED");
        assignment.setAssignedAt(LocalDateTime.now());
        if (request.note() != null && !request.note().isBlank()) {
            assignment.setNote(request.note().trim());
        }

        DeliveryAssignment saved = repository.save(assignment);

        if (previousDriverId != null && !previousDriverId.equals(driver.id())) {
            updateDriverStatusSafely(previousDriverId, "AVAILABLE");
        }
        updateDriverStatusSafely(driver.id(), "BUSY");

        publishAssignedEvent(saved);
        return toResponse(saved);
    }

    @Transactional
    public AssignmentResponse updateStatus(Long id, AssignmentStatusRequest request) {
        DeliveryAssignment assignment = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu phân công với ID: " + id));
        String newStatus = request.status().trim().toUpperCase();
        assignment.setStatus(newStatus);
        DeliveryAssignment saved = repository.save(assignment);

        if (("COMPLETED".equals(newStatus) || "CANCELLED".equals(newStatus)) && saved.getDriverId() != null) {
            updateDriverStatusSafely(saved.getDriverId(), "AVAILABLE");
        }
        log.info("Updated assignment id={} status={}", id, newStatus);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        DeliveryAssignment assignment = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu phân công với ID: " + id));
        if (assignment.getDriverId() != null && !"COMPLETED".equals(assignment.getStatus())) {
            updateDriverStatusSafely(assignment.getDriverId(), "AVAILABLE");
        }
        repository.delete(assignment);
        log.info("Deleted assignment id={}", id);
    }

    private DriverResponse validateAvailableDriver(Long driverId) {
        DriverResponse driver = driverClient.getById(driverId);
        if (driver == null) {
            throw new ResourceNotFoundException("Không tìm thấy tài xế với ID: " + driverId);
        }
        if (!"AVAILABLE".equalsIgnoreCase(driver.status())) {
            throw new BadRequestException("Tài xế " + driver.fullName() + " hiện không sẵn sàng (trạng thái: " + driver.status() + ")");
        }
        return driver;
    }

    private void updateDriverStatusSafely(Long driverId, String status) {
        try {
            driverClient.updateStatus(driverId, status);
        } catch (Exception ex) {
            log.warn("Failed to update driverId={} status to {}: {}", driverId, status, ex.getMessage());
        }
    }

    private void publishAssignedEvent(DeliveryAssignment saved) {
        eventProducer.sendDeliveryAssignedEvent(new DeliveryAssignedEvent(
                UUID.randomUUID().toString(),
                saved.getId(),
                saved.getDeliveryId(),
                saved.getTrackingCode(),
                saved.getDriverId(),
                saved.getDriverName(),
                saved.getDriverPhone(),
                saved.getVehiclePlate(),
                saved.getAssignedAt()
        ));
    }
}
