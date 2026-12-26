package com.example.assignmentservice.messaging;

import com.example.assignmentservice.client.DriverClient;
import com.example.assignmentservice.config.RabbitMQConfig;
import com.example.assignmentservice.dto.DeliveryCreatedEvent;
import com.example.assignmentservice.dto.DeliveryStatusChangedEvent;
import com.example.assignmentservice.entity.DeliveryAssignment;
import com.example.assignmentservice.entity.ProcessedEvent;
import com.example.assignmentservice.repository.DeliveryAssignmentRepository;
import com.example.assignmentservice.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AssignmentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(AssignmentEventConsumer.class);

    private final DeliveryAssignmentRepository assignmentRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final DriverClient driverClient;

    public AssignmentEventConsumer(
            DeliveryAssignmentRepository assignmentRepository,
            ProcessedEventRepository processedEventRepository,
            DriverClient driverClient) {
        this.assignmentRepository = assignmentRepository;
        this.processedEventRepository = processedEventRepository;
        this.driverClient = driverClient;
    }

    @RabbitListener(queues = RabbitMQConfig.DELIVERY_CREATED_QUEUE)
    @Transactional
    public void handleDeliveryCreated(DeliveryCreatedEvent event) {
        if (event == null || event.eventId() == null || event.deliveryId() == null
                || event.trackingCode() == null || event.trackingCode().isBlank()) {
            log.error("Invalid DeliveryCreatedEvent payload: {}", event);
            throw new AmqpRejectAndDontRequeueException("DeliveryCreatedEvent không hợp lệ");
        }

        if (processedEventRepository.existsByEventId(event.eventId())
                || assignmentRepository.existsByDeliveryId(event.deliveryId())) {
            log.warn("Duplicate DeliveryCreatedEvent ignored eventId={} deliveryId={}",
                    event.eventId(), event.deliveryId());
            return;
        }

        DeliveryAssignment assignment = new DeliveryAssignment();
        assignment.setDeliveryId(event.deliveryId());
        assignment.setTrackingCode(event.trackingCode().trim().toUpperCase());
        assignment.setPickupAddress(event.pickupAddress() != null ? event.pickupAddress() : "Chưa cập nhật");
        assignment.setDeliveryAddress(event.deliveryAddress() != null ? event.deliveryAddress() : "Chưa cập nhật");
        assignment.setStatus("WAITING_ASSIGNMENT");
        assignment.setNote("Tạo tự động từ RabbitMQ khi đơn hàng được khởi tạo");

        assignmentRepository.save(assignment);
        processedEventRepository.save(new ProcessedEvent(event.eventId(), "DELIVERY_CREATED"));
        log.info("Created WAITING_ASSIGNMENT from RabbitMQ for deliveryId={} trackingCode={}",
                event.deliveryId(), event.trackingCode());
    }

    @RabbitListener(queues = RabbitMQConfig.DELIVERY_STATUS_QUEUE)
    @Transactional
    public void handleDeliveryStatusChanged(DeliveryStatusChangedEvent event) {
        if (event == null || event.eventId() == null || event.deliveryId() == null
                || event.newStatus() == null || event.newStatus().isBlank()) {
            log.error("Invalid DeliveryStatusChangedEvent payload: {}", event);
            throw new AmqpRejectAndDontRequeueException("DeliveryStatusChangedEvent không hợp lệ");
        }

        if (processedEventRepository.existsByEventId(event.eventId())) {
            log.warn("Duplicate DeliveryStatusChangedEvent ignored eventId={}", event.eventId());
            return;
        }

        assignmentRepository.findByDeliveryId(event.deliveryId()).ifPresent(assignment -> {
            String newDeliveryStatus = event.newStatus().trim().toUpperCase();
            switch (newDeliveryStatus) {
                case "IN_TRANSIT" -> assignment.setStatus("IN_TRANSIT");
                case "DELIVERED" -> {
                    assignment.setStatus("COMPLETED");
                    releaseDriverSafely(assignment.getDriverId());
                }
                case "CANCELLED" -> {
                    assignment.setStatus("CANCELLED");
                    releaseDriverSafely(assignment.getDriverId());
                }
                default -> {
                    // PENDING / CONFIRMED keep current assignment state
                }
            }
            assignmentRepository.save(assignment);
            log.info("Synced assignment status for deliveryId={} -> {}", event.deliveryId(), assignment.getStatus());
        });

        processedEventRepository.save(new ProcessedEvent(event.eventId(), "DELIVERY_STATUS_CHANGED"));
    }

    private void releaseDriverSafely(Long driverId) {
        if (driverId == null) {
            return;
        }
        try {
            driverClient.updateStatus(driverId, "AVAILABLE");
            log.info("Released driverId={} back to AVAILABLE", driverId);
        } catch (Exception ex) {
            log.warn("Could not release driverId={} via RestClient: {}", driverId, ex.getMessage());
        }
    }
}
