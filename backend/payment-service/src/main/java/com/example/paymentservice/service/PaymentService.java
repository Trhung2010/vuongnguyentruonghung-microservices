package com.example.paymentservice.service;

import com.example.paymentservice.client.DeliveryClient;
import com.example.paymentservice.dto.*;
import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.exception.BadRequestException;
import com.example.paymentservice.exception.ResourceNotFoundException;
import com.example.paymentservice.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository repository;
    private final DeliveryClient deliveryClient;

    public PaymentService(PaymentRepository repository, DeliveryClient deliveryClient) {
        this.repository = repository;
        this.deliveryClient = deliveryClient;
    }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getPaymentCode(),
                p.getDeliveryId(),
                p.getTrackingCode(),
                p.getCustomerId(),
                p.getCustomerName(),
                p.getShippingFee(),
                p.getCodAmount(),
                p.getTotalAmount(),
                p.getPaymentMethod(),
                p.getStatus(),
                p.getNote(),
                p.getPaidAt(),
                p.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<PaymentResponse> search(String keyword, String status, int page, int size) {
        Page<Payment> result = repository.search(
                keyword != null ? keyword.trim() : null,
                status != null ? status.trim() : null,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return new PageResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public PaymentResponse getById(Long id) {
        Payment payment = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giao dịch thanh toán với ID: " + id));
        return toResponse(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getByDeliveryId(Long deliveryId) {
        Payment payment = repository.findByDeliveryId(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Chưa có giao dịch thanh toán cho đơn giao hàng ID: " + deliveryId));
        return toResponse(payment);
    }

    @Transactional
    public PaymentResponse create(PaymentRequest request) {
        if (repository.existsByDeliveryId(request.deliveryId())) {
            throw new BadRequestException("Đơn giao hàng ID " + request.deliveryId() + " đã có hóa đơn thanh toán");
        }

        DeliveryResponse delivery = deliveryClient.getById(request.deliveryId());
        if (delivery == null) {
            throw new ResourceNotFoundException("Không tìm thấy đơn giao hàng với ID: " + request.deliveryId());
        }
        if ("CANCELLED".equalsIgnoreCase(delivery.status())) {
            throw new BadRequestException("Không thể tạo hóa đơn cho đơn giao hàng đã hủy");
        }

        Payment payment = new Payment();
        payment.setPaymentCode(generatePaymentCode());
        payment.setDeliveryId(delivery.id());
        payment.setTrackingCode(delivery.trackingCode());
        payment.setCustomerId(delivery.customerId());
        payment.setCustomerName(delivery.customerName());
        payment.setShippingFee(delivery.shippingFee());
        payment.setCodAmount(delivery.codAmount());
        payment.setTotalAmount(delivery.totalAmount());
        payment.setPaymentMethod(
                request.paymentMethod() != null && !request.paymentMethod().isBlank()
                        ? request.paymentMethod().trim().toUpperCase()
                        : "COD"
        );
        payment.setStatus("UNPAID");
        payment.setNote(request.note() != null ? request.note().trim() : null);

        Payment saved = repository.save(payment);
        log.info("Created payment {} for deliveryId={}", saved.getPaymentCode(), saved.getDeliveryId());
        return toResponse(saved);
    }

    @Transactional
    public PaymentResponse confirmPaid(Long id, PaymentConfirmRequest request) {
        Payment payment = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giao dịch thanh toán với ID: " + id));

        if ("PAID".equalsIgnoreCase(payment.getStatus())) {
            throw new BadRequestException("Giao dịch " + payment.getPaymentCode() + " đã được thanh toán trước đó");
        }
        if ("CANCELLED".equalsIgnoreCase(payment.getStatus())) {
            throw new BadRequestException("Không thể xác nhận thanh toán cho giao dịch đã hủy");
        }

        // Xac thuc lai trang thai don hang qua RestClient truoc khi chot thu tien
        DeliveryResponse delivery = deliveryClient.getById(payment.getDeliveryId());
        if (delivery != null && "CANCELLED".equalsIgnoreCase(delivery.status())) {
            throw new BadRequestException("Đơn giao hàng " + payment.getTrackingCode() + " đã bị hủy, không thể thu tiền");
        }

        payment.setPaymentMethod(request.paymentMethod().trim().toUpperCase());
        payment.setStatus("PAID");
        payment.setPaidAt(LocalDateTime.now());
        if (request.note() != null && !request.note().isBlank()) {
            payment.setNote(request.note().trim());
        }

        Payment saved = repository.save(payment);
        log.info("Confirmed payment {} as PAID via {}", saved.getPaymentCode(), saved.getPaymentMethod());
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Payment payment = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giao dịch thanh toán với ID: " + id));
        repository.delete(payment);
        log.info("Deleted payment id={}", id);
    }

    private String generatePaymentCode() {
        String datePart = DateTimeFormatter.ofPattern("yyMMdd").format(LocalDateTime.now());
        String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "PAY-" + datePart + "-" + randomPart;
    }
}
