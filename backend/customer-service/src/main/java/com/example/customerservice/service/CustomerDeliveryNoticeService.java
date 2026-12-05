package com.example.customerservice.service;

import com.example.customerservice.entity.CustomerDeliveryNotice;
import com.example.customerservice.exception.ResourceNotFoundException;
import com.example.customerservice.repository.CustomerDeliveryNoticeRepository;
import com.example.customerservice.repository.CustomerRepository;
import com.example.shared.messaging.DeliveryCreatedEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerDeliveryNoticeService {

    private final CustomerRepository customerRepository;
    private final CustomerDeliveryNoticeRepository noticeRepository;

    public CustomerDeliveryNoticeService(CustomerRepository customerRepository,
            CustomerDeliveryNoticeRepository noticeRepository) {
        this.customerRepository = customerRepository;
        this.noticeRepository = noticeRepository;
    }

    @Transactional
    public void record(DeliveryCreatedEvent event) {
        if (event == null || event.eventId() == null || event.eventId().isBlank()
                || event.customerId() == null || event.deliveryId() == null
                || event.trackingCode() == null || event.trackingCode().isBlank()
                || event.receiverName() == null || event.receiverName().isBlank()
                || event.deliveryAddress() == null || event.deliveryAddress().isBlank()
                || event.totalAmount() == null || event.occurredAt() == null) {
            throw new IllegalArgumentException("DeliveryCreatedEvent thiếu hoặc sai dữ liệu bắt buộc");
        }

        if (noticeRepository.existsByEventId(event.eventId())) {
            return; // Idempotency: không ghi nhận trùng khi RabbitMQ redeliver.
        }

        if (!customerRepository.existsById(event.customerId())) {
            throw new ResourceNotFoundException(
                    "Không tìm thấy khách hàng khi ghi nhận vận đơn: " + event.customerId());
        }

        noticeRepository.save(new CustomerDeliveryNotice(
                event.eventId(), event.customerId(), event.deliveryId(),
                event.trackingCode(), event.receiverName(), event.deliveryAddress(),
                event.totalAmount(), event.occurredAt()
        ));
    }

    @Transactional(readOnly = true)
    public List<CustomerDeliveryNotice> getByCustomerId(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Không tìm thấy khách hàng với ID: " + customerId);
        }
        return noticeRepository.findByCustomerIdOrderByOccurredAtDesc(customerId);
    }
}
