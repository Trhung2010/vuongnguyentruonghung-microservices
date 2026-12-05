package com.example.customerservice.messaging;

import com.example.customerservice.config.RabbitMQConfig;
import com.example.customerservice.exception.ResourceNotFoundException;
import com.example.customerservice.service.CustomerDeliveryNoticeService;
import com.example.shared.messaging.DeliveryCreatedEvent;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DeliveryEventConsumer {

    private final CustomerDeliveryNoticeService noticeService;

    public DeliveryEventConsumer(CustomerDeliveryNoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @RabbitListener(queues = RabbitMQConfig.DELIVERY_QUEUE)
    public void receive(DeliveryCreatedEvent event) {
        try {
            noticeService.record(event);
            System.out.println("Customer Service - Đã ghi nhận sự kiện vận đơn: "
                    + event.trackingCode());
        } catch (IllegalArgumentException | ResourceNotFoundException ex) {
            // Dữ liệu không hợp lệ không được requeue vô hạn; broker chuyển sang DLQ.
            throw new AmqpRejectAndDontRequeueException("Không thể xử lý DeliveryCreatedEvent", ex);
        }
    }
}
