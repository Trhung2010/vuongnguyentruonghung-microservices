package com.example.paymentservice;

import com.example.paymentservice.client.DeliveryClient;
import com.example.paymentservice.dto.DeliveryCreatedEvent;
import com.example.paymentservice.dto.DeliveryResponse;
import com.example.paymentservice.dto.PaymentConfirmRequest;
import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.exception.BadRequestException;
import com.example.paymentservice.messaging.PaymentEventConsumer;
import com.example.paymentservice.repository.PaymentRepository;
import com.example.paymentservice.repository.ProcessedEventRepository;
import com.example.paymentservice.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceApplicationTests {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private ProcessedEventRepository processedEventRepository;

    @Mock
    private DeliveryClient deliveryClient;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void confirmPaidVerifiesDeliveryAndMarksPaid() {
        Payment p = new Payment();
        p.setId(2L);
        p.setPaymentCode("PAY-261128-P20002");
        p.setDeliveryId(2L);
        p.setTrackingCode("DLV-261128-B20002");
        p.setStatus("UNPAID");

        DeliveryResponse delivery = new DeliveryResponse(
                2L, "DLV-261128-B20002", 2L, "Trần Thị Bình", "0901234562",
                new BigDecimal("64600"), new BigDecimal("520000"), new BigDecimal("584600"),
                "DELIVERED", LocalDateTime.now()
        );

        when(paymentRepository.findById(2L)).thenReturn(Optional.of(p));
        when(deliveryClient.getById(2L)).thenReturn(delivery);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        var res = paymentService.confirmPaid(2L, new PaymentConfirmRequest("BANK_TRANSFER", "Đã nhận"));
        assertEquals("PAID", res.status());
        assertEquals("BANK_TRANSFER", res.paymentMethod());
        assertNotNull(res.paidAt());
    }

    @Test
    void confirmPaidRejectsCancelledDelivery() {
        Payment p = new Payment();
        p.setId(4L);
        p.setPaymentCode("PAY-4");
        p.setDeliveryId(4L);
        p.setTrackingCode("DLV-4");
        p.setStatus("UNPAID");

        DeliveryResponse cancelled = new DeliveryResponse(
                4L, "DLV-4", 4L, "Dung", "0901234564",
                BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN, "CANCELLED", LocalDateTime.now()
        );

        when(paymentRepository.findById(4L)).thenReturn(Optional.of(p));
        when(deliveryClient.getById(4L)).thenReturn(cancelled);

        assertThrows(BadRequestException.class,
                () -> paymentService.confirmPaid(4L, new PaymentConfirmRequest("COD", null)));
    }

    @Test
    void consumerPreventsDuplicatePaymentCreation() {
        PaymentEventConsumer consumer = new PaymentEventConsumer(paymentRepository, processedEventRepository);
        DeliveryCreatedEvent event = new DeliveryCreatedEvent(
                "evt-pay-1", 10L, "DLV-10", 1L, "An", "A", "B",
                new BigDecimal("20000"), BigDecimal.ZERO, new BigDecimal("20000"), LocalDateTime.now()
        );

        when(processedEventRepository.existsByEventId("evt-pay-1")).thenReturn(false);
        when(paymentRepository.existsByDeliveryId(10L)).thenReturn(true);

        consumer.handleDeliveryCreated(event);
        verify(paymentRepository, never()).save(any());
    }
}
