package com.example.assignmentservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "delivery.exchange";
    public static final String DELIVERY_CREATED_QUEUE = "assignment.delivery.created.queue";
    public static final String DELIVERY_STATUS_QUEUE = "assignment.delivery.status.queue";
    public static final String ROUTING_DELIVERY_CREATED = "delivery.created";
    public static final String ROUTING_DELIVERY_STATUS_CHANGED = "delivery.status.changed";
    public static final String ROUTING_ASSIGNMENT_ASSIGNED = "assignment.assigned";

    @Bean
    public TopicExchange deliveryExchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public Queue assignmentDeliveryCreatedQueue() {
        return new Queue(DELIVERY_CREATED_QUEUE, true);
    }

    @Bean
    public Queue assignmentDeliveryStatusQueue() {
        return new Queue(DELIVERY_STATUS_QUEUE, true);
    }

    @Bean
    public Binding bindDeliveryCreated(Queue assignmentDeliveryCreatedQueue, TopicExchange deliveryExchange) {
        return BindingBuilder.bind(assignmentDeliveryCreatedQueue)
                .to(deliveryExchange)
                .with(ROUTING_DELIVERY_CREATED);
    }

    @Bean
    public Binding bindDeliveryStatus(Queue assignmentDeliveryStatusQueue, TopicExchange deliveryExchange) {
        return BindingBuilder.bind(assignmentDeliveryStatusQueue)
                .to(deliveryExchange)
                .with(ROUTING_DELIVERY_STATUS_CHANGED);
    }

    @Bean
    public MessageConverter jacksonMessageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }
}
