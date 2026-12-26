package com.example.paymentservice.messaging;

import com.example.paymentservice.config.RabbitMQConfig;
import com.example.paymentservice.dto.DeliveryCreatedEvent;
import com.example.paymentservice.dto.DeliveryStatusChangedEvent;
import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.entity.ProcessedEvent;
import com.example.paymentservice.repository.PaymentRepository;
import com.example.paymentservice.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);

    private final PaymentRepository paymentRepository;
    private final ProcessedEventRepository processedEventRepository;

    public PaymentEventConsumer(
            PaymentRepository paymentRepository,
            ProcessedEventRepository processedEventRepository) {
        this.paymentRepository = paymentRepository;
        this.processedEventRepository = processedEventRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.DELIVERY_CREATED_QUEUE)
    @Transactional
    public void handleDeliveryCreated(DeliveryCreatedEvent event) {
        if (event == null || event.eventId() == null || event.deliveryId() == null
                || event.trackingCode() == null || event.trackingCode().isBlank()
                || event.totalAmount() == null || event.totalAmount().compareTo(BigDecimal.ZERO) < 0) {
            log.error("Invalid DeliveryCreatedEvent payload in payment-service: {}", event);
            throw new AmqpRejectAndDontRequeueException("DeliveryCreatedEvent không hợp lệ");
        }

        if (processedEventRepository.existsByEventId(event.eventId())
                || paymentRepository.existsByDeliveryId(event.deliveryId())) {
            log.warn("Duplicate DeliveryCreatedEvent ignored in payment-service eventId={} deliveryId={}",
                    event.eventId(), event.deliveryId());
            return;
        }

        Payment payment = new Payment();
        payment.setPaymentCode(generatePaymentCode());
        payment.setDeliveryId(event.deliveryId());
        payment.setTrackingCode(event.trackingCode().trim().toUpperCase());
        payment.setCustomerId(event.customerId() != null ? event.customerId() : 0L);
        payment.setCustomerName(event.customerName() != null ? event.customerName() : "Khách hàng");
        payment.setShippingFee(event.shippingFee() != null ? event.shippingFee() : BigDecimal.ZERO);
        payment.setCodAmount(event.codAmount() != null ? event.codAmount() : BigDecimal.ZERO);
        payment.setTotalAmount(event.totalAmount());
        payment.setPaymentMethod("COD");
        payment.setStatus("UNPAID");
        payment.setNote("Tạo tự động từ RabbitMQ khi đơn giao hàng được tạo");

        paymentRepository.save(payment);
        processedEventRepository.save(new ProcessedEvent(event.eventId(), "DELIVERY_CREATED"));
        log.info("Auto-created UNPAID payment {} for deliveryId={} trackingCode={}",
                payment.getPaymentCode(), event.deliveryId(), event.trackingCode());
    }

    @RabbitListener(queues = RabbitMQConfig.DELIVERY_STATUS_QUEUE)
    @Transactional
    public void handleDeliveryStatusChanged(DeliveryStatusChangedEvent event) {
        if (event == null || event.eventId() == null || event.deliveryId() == null
                || event.newStatus() == null || event.newStatus().isBlank()) {
            log.error("Invalid DeliveryStatusChangedEvent payload in payment-service: {}", event);
            throw new AmqpRejectAndDontRequeueException("DeliveryStatusChangedEvent không hợp lệ");
        }

        if (processedEventRepository.existsByEventId(event.eventId())) {
            log.warn("Duplicate DeliveryStatusChangedEvent ignored in payment-service eventId={}", event.eventId());
            return;
        }

        paymentRepository.findByDeliveryId(event.deliveryId()).ifPresent(payment -> {
            if ("CANCELLED".equalsIgnoreCase(event.newStatus())) {
                if ("PAID".equalsIgnoreCase(payment.getStatus())) {
                    payment.setStatus("REFUNDED");
                    payment.setNote("Đơn giao hàng đã hủy - cần hoàn tiền");
                } else {
                    payment.setStatus("CANCELLED");
                    payment.setNote("Đơn giao hàng đã hủy");
                }
                paymentRepository.save(payment);
                log.info("Updated payment {} status to {} due to delivery cancellation",
                        payment.getPaymentCode(), payment.getStatus());
            }
        });

        processedEventRepository.save(new ProcessedEvent(event.eventId(), "DELIVERY_STATUS_CHANGED"));
    }

    private String generatePaymentCode() {
        String datePart = DateTimeFormatter.ofPattern("yyMMdd").format(LocalDateTime.now());
        String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "PAY-" + datePart + "-" + randomPart;
    }
}
