package com.example.paymentservice.config;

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
    public static final String DELIVERY_CREATED_QUEUE = "payment.delivery.created.queue";
    public static final String DELIVERY_STATUS_QUEUE = "payment.delivery.status.queue";
    public static final String ROUTING_DELIVERY_CREATED = "delivery.created";
    public static final String ROUTING_DELIVERY_STATUS_CHANGED = "delivery.status.changed";

    @Bean
    public TopicExchange deliveryExchange() {
        return new TopicExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public Queue paymentDeliveryCreatedQueue() {
        return new Queue(DELIVERY_CREATED_QUEUE, true);
    }

    @Bean
    public Queue paymentDeliveryStatusQueue() {
        return new Queue(DELIVERY_STATUS_QUEUE, true);
    }

    @Bean
    public Binding bindPaymentDeliveryCreated(Queue paymentDeliveryCreatedQueue, TopicExchange deliveryExchange) {
        return BindingBuilder.bind(paymentDeliveryCreatedQueue)
                .to(deliveryExchange)
                .with(ROUTING_DELIVERY_CREATED);
    }

    @Bean
    public Binding bindPaymentDeliveryStatus(Queue paymentDeliveryStatusQueue, TopicExchange deliveryExchange) {
        return BindingBuilder.bind(paymentDeliveryStatusQueue)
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
