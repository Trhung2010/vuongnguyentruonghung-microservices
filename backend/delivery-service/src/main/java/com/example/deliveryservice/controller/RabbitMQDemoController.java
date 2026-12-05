package com.example.deliveryservice.controller;

import com.example.deliveryservice.messaging.DeliveryEventProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demo/rabbitmq")
public class RabbitMQDemoController {

    private final DeliveryEventProducer producer;

    public RabbitMQDemoController(DeliveryEventProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/string")
    public ResponseEntity<String> sendString(@RequestBody String message) {
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest().body("Message không được để trống");
        }
        producer.publishText(message);
        return ResponseEntity.accepted().body("Đã đưa String Message vào RabbitMQ");
    }
}
