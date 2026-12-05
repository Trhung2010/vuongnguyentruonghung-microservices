package com.example.customerservice.messaging;

import com.example.customerservice.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class StringMessageConsumer {

    @RabbitListener(queues = RabbitMQConfig.STRING_DEMO_QUEUE)
    public void receive(String message) {
        System.out.println("Customer Service - Nhận String Message: " + message);
        System.out.println("Consumer Thread: " + Thread.currentThread().getName());
    }
}
