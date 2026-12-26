package com.example.deliveryservice.config;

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
    public static final String DELIVERY_ASSIGNMENT_QUEUE = "delivery.assignment.queue";
    public static final String DELIVERY_REMINDER_QUEUE = "delivery.reminder.queue";
    public static final String ROUTING_DELIVERY_CREATED = "delivery.created";
    public static final String ROUTING_DELIVERY_STATUS_CHANGED = "delivery.status.changed";
    public static final String ROUTING_ASSIGNMENT_ASSIGNED = "assignment.assigned";
    public static final String ROUTING_DELIVERY_REMINDER = "delivery.reminder";

    @Bean
    public TopicExchange deliveryExchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public Queue deliveryAssignmentQueue() {
        return new Queue(DELIVERY_ASSIGNMENT_QUEUE, true);
    }

    @Bean
    public Queue deliveryReminderQueue() {
        return new Queue(DELIVERY_REMINDER_QUEUE, true);
    }

    @Bean
    public Binding bindDeliveryAssignment(Queue deliveryAssignmentQueue, TopicExchange deliveryExchange) {
        return BindingBuilder.bind(deliveryAssignmentQueue)
                .to(deliveryExchange)
                .with(ROUTING_ASSIGNMENT_ASSIGNED);
    }

    @Bean
    public Binding bindDeliveryReminder(Queue deliveryReminderQueue, TopicExchange deliveryExchange) {
        return BindingBuilder.bind(deliveryReminderQueue)
                .to(deliveryExchange)
                .with(ROUTING_DELIVERY_REMINDER);
    }

    @Bean
    public MessageConverter jacksonMessageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }
}
