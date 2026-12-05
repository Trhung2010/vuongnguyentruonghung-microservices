package com.example.customerservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Qualifier;

@Configuration
public class RabbitMQConfig {

    public static final String DELIVERY_EXCHANGE = "delivery.events";
    public static final String DELIVERY_ROUTING_KEY = "delivery.created";
    public static final String DELIVERY_QUEUE = "customer.delivery-created.queue";
    public static final String DELIVERY_DLX = "delivery.events.dlx";
    public static final String DELIVERY_DLQ = "customer.delivery-created.dlq";
    public static final String DELIVERY_DLQ_ROUTING_KEY = "delivery.created.dead";
    public static final String STRING_DEMO_QUEUE = "lab04.string-demo.queue";
    public static final String STRING_DEMO_ROUTING_KEY = "lab04.string";

    @Bean
    DirectExchange deliveryExchange() {
        return new DirectExchange(DELIVERY_EXCHANGE, true, false);
    }

    @Bean
    DirectExchange deliveryDeadLetterExchange() {
        return new DirectExchange(DELIVERY_DLX, true, false);
    }

    @Bean
    Queue stringDemoQueue() {
        return QueueBuilder.durable(STRING_DEMO_QUEUE).build();
    }

    @Bean
    Binding stringDemoBinding(@Qualifier("stringDemoQueue") Queue stringDemoQueue,
            @Qualifier("deliveryExchange") DirectExchange deliveryExchange) {
        return BindingBuilder.bind(stringDemoQueue).to(deliveryExchange).with(STRING_DEMO_ROUTING_KEY);
    }

    @Bean
    Queue customerDeliveryCreatedQueue() {
        return QueueBuilder.durable(DELIVERY_QUEUE)
                .deadLetterExchange(DELIVERY_DLX)
                .deadLetterRoutingKey(DELIVERY_DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    Queue customerDeliveryCreatedDeadLetterQueue() {
        return QueueBuilder.durable(DELIVERY_DLQ).build();
    }

    @Bean
    Binding deliveryCreatedBinding(@Qualifier("customerDeliveryCreatedQueue") Queue customerDeliveryCreatedQueue,
            @Qualifier("deliveryExchange") DirectExchange deliveryExchange) {
        return BindingBuilder.bind(customerDeliveryCreatedQueue)
                .to(deliveryExchange)
                .with(DELIVERY_ROUTING_KEY);
    }

    @Bean
    Binding deliveryDeadLetterBinding(
            @Qualifier("customerDeliveryCreatedDeadLetterQueue") Queue customerDeliveryCreatedDeadLetterQueue,
            @Qualifier("deliveryDeadLetterExchange") DirectExchange deliveryDeadLetterExchange) {
        return BindingBuilder.bind(customerDeliveryCreatedDeadLetterQueue)
                .to(deliveryDeadLetterExchange)
                .with(DELIVERY_DLQ_ROUTING_KEY);
    }

    @Bean
    JacksonJsonMessageConverter jacksonJsonMessageConverter() {
        return new JacksonJsonMessageConverter("com.example.shared.messaging");
    }
}
