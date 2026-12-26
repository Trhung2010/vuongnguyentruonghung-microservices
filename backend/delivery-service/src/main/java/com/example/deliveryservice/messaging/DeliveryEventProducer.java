package com.example.deliveryservice.messaging;

import com.example.deliveryservice.config.RabbitMQConfig;
import com.example.deliveryservice.dto.DeliveryCreatedEvent;
import com.example.deliveryservice.dto.DeliveryReminderEvent;
import com.example.deliveryservice.dto.DeliveryStatusChangedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class DeliveryEventProducer {

    private static final Logger log = LoggerFactory.getLogger(DeliveryEventProducer.class);
    private final RabbitTemplate rabbitTemplate;

    public DeliveryEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendDeliveryCreatedEvent(DeliveryCreatedEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.ROUTING_DELIVERY_CREATED,
                    event
            );
            log.info("Published DeliveryCreatedEvent eventId={} deliveryId={} trackingCode={}",
                    event.eventId(), event.deliveryId(), event.trackingCode());
        } catch (Exception ex) {
            log.warn("Could not publish DeliveryCreatedEvent to RabbitMQ (deliveryId={}): {}",
                    event.deliveryId(), ex.getMessage());
        }
    }

    public void sendDeliveryStatusChangedEvent(DeliveryStatusChangedEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.ROUTING_DELIVERY_STATUS_CHANGED,
                    event
            );
            log.info("Published DeliveryStatusChangedEvent eventId={} deliveryId={} {} -> {}",
                    event.eventId(), event.deliveryId(), event.oldStatus(), event.newStatus());
        } catch (Exception ex) {
            log.warn("Could not publish DeliveryStatusChangedEvent to RabbitMQ (deliveryId={}): {}",
                    event.deliveryId(), ex.getMessage());
        }
    }

    public void sendDeliveryReminderEvent(DeliveryReminderEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.ROUTING_DELIVERY_REMINDER,
                    event
            );
            log.info("Published DeliveryReminderEvent eventId={} trackingCode={}",
                    event.eventId(), event.trackingCode());
        } catch (Exception ex) {
            log.warn("Could not publish DeliveryReminderEvent to RabbitMQ (deliveryId={}): {}",
                    event.deliveryId(), ex.getMessage());
        }
    }
}
