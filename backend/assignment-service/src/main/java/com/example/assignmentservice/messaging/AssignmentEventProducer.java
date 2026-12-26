package com.example.assignmentservice.messaging;

import com.example.assignmentservice.config.RabbitMQConfig;
import com.example.assignmentservice.dto.DeliveryAssignedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class AssignmentEventProducer {

    private static final Logger log = LoggerFactory.getLogger(AssignmentEventProducer.class);
    private final RabbitTemplate rabbitTemplate;

    public AssignmentEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendDeliveryAssignedEvent(DeliveryAssignedEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.ROUTING_ASSIGNMENT_ASSIGNED,
                    event
            );
            log.info("Published DeliveryAssignedEvent eventId={} deliveryId={} driverId={}",
                    event.eventId(), event.deliveryId(), event.driverId());
        } catch (Exception ex) {
            log.warn("Could not publish DeliveryAssignedEvent to RabbitMQ (deliveryId={}): {}",
                    event.deliveryId(), ex.getMessage());
        }
    }
}
