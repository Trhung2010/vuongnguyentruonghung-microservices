package com.example.paymentservice.config;

import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.repository.PaymentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner seedPaymentData(PaymentRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }

            repository.saveAll(List.of(
                    createPayment("PAY-261128-P10001", 1L, "DLV-261128-A10001", 1L, "Nguyễn Văn An",
                            "27500", "350000", "377500", "COD", "PAID", "Tài xế đã nộp tiền COD", LocalDateTime.now().minusDays(1)),
                    createPayment("PAY-261128-P20002", 2L, "DLV-261128-B20002", 2L, "Trần Thị Bình",
                            "64600", "520000", "584600", "COD", "UNPAID", "Chờ thu COD khi giao", null),
                    createPayment("PAY-261128-P30003", 3L, "DLV-261128-C30003", 3L, "Lê Hoàng Cường",
                            "39000", "0", "39000", "BANK_TRANSFER", "PAID", "Đã chuyển khoản phí ship", LocalDateTime.now().minusHours(4)),
                    createPayment("PAY-261128-P40004", 4L, "DLV-261128-D40004", 4L, "Phạm Minh Dung",
                            "51000", "890000", "941000", "COD", "UNPAID", "Chờ xử lý đơn", null),
                    createPayment("PAY-261128-P50005", 5L, "DLV-261128-E50005", 5L, "Võ Quốc Em",
                            "36000", "1200000", "1236000", "COD", "UNPAID", "Chờ xử lý đơn", null)
            ));
        };
    }

    private Payment createPayment(
            String paymentCode, Long deliveryId, String trackingCode, Long customerId,
            String customerName, String shippingFee, String codAmount, String totalAmount,
            String paymentMethod, String status, String note, LocalDateTime paidAt) {
        Payment p = new Payment();
        p.setPaymentCode(paymentCode);
        p.setDeliveryId(deliveryId);
        p.setTrackingCode(trackingCode);
        p.setCustomerId(customerId);
        p.setCustomerName(customerName);
        p.setShippingFee(new BigDecimal(shippingFee));
        p.setCodAmount(new BigDecimal(codAmount));
        p.setTotalAmount(new BigDecimal(totalAmount));
        p.setPaymentMethod(paymentMethod);
        p.setStatus(status);
        p.setNote(note);
        p.setPaidAt(paidAt);
        return p;
    }
}
