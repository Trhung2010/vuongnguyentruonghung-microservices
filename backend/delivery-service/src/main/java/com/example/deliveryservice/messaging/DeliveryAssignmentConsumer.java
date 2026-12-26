package com.example.deliveryservice.messaging;

import com.example.deliveryservice.config.RabbitMQConfig;
import com.example.deliveryservice.dto.DeliveryAssignedEvent;
import com.example.deliveryservice.entity.ProcessedEvent;
import com.example.deliveryservice.repository.DeliveryRepository;
import com.example.deliveryservice.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DeliveryAssignmentConsumer {

    private static final Logger log = LoggerFactory.getLogger(DeliveryAssignmentConsumer.class);

    private final DeliveryRepository deliveryRepository;
    private final ProcessedEventRepository processedEventRepository;

    public DeliveryAssignmentConsumer(
            DeliveryRepository deliveryRepository,
            ProcessedEventRepository processedEventRepository) {
        this.deliveryRepository = deliveryRepository;
        this.processedEventRepository = processedEventRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.DELIVERY_ASSIGNMENT_QUEUE)
    @Transactional
    public void handleDeliveryAssigned(DeliveryAssignedEvent event) {
        if (event == null || event.eventId() == null || event.deliveryId() == null
                || event.driverName() == null || event.driverName().isBlank()) {
            log.error("Invalid DeliveryAssignedEvent payload: {}", event);
            throw new AmqpRejectAndDontRequeueException("DeliveryAssignedEvent không hợp lệ");
        }

        if (processedEventRepository.existsByEventId(event.eventId())) {
            log.warn("Duplicate DeliveryAssignedEvent ignored eventId={}", event.eventId());
            return;
        }

        deliveryRepository.findById(event.deliveryId()).ifPresent(delivery -> {
            if ("PENDING".equalsIgnoreCase(delivery.getStatus())) {
                delivery.setStatus("CONFIRMED");
            }
            String driverSummary = "Tài xế phụ trách: " + event.driverName()
                    + (event.vehiclePlate() != null ? " (" + event.vehiclePlate() + ")" : "");
            if (delivery.getNote() == null || delivery.getNote().isBlank()) {
                delivery.setNote(driverSummary);
            } else if (!delivery.getNote().contains(event.driverName())) {
                delivery.setNote(delivery.getNote() + " | " + driverSummary);
            }
            deliveryRepository.save(delivery);
            log.info("Updated deliveryId={} after driver assignment -> status={}",
                    delivery.getId(), delivery.getStatus());
        });

        processedEventRepository.save(new ProcessedEvent(event.eventId(), "DELIVERY_ASSIGNED"));
    }
}
