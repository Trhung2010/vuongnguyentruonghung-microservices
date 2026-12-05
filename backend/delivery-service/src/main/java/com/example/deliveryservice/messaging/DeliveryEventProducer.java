package com.example.deliveryservice.messaging;

import com.example.deliveryservice.config.RabbitMQConfig;
import com.example.shared.messaging.DeliveryCreatedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class DeliveryEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public DeliveryEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishText(String message) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.DELIVERY_EXCHANGE,
                RabbitMQConfig.STRING_DEMO_ROUTING_KEY,
                message
        );
    }

    public void publish(DeliveryCreatedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.DELIVERY_EXCHANGE,
                RabbitMQConfig.DELIVERY_ROUTING_KEY,
                event
        );
    }
}
