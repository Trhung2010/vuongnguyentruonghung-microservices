package com.example.customerservice.repository;

import com.example.customerservice.entity.CustomerDeliveryNotice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomerDeliveryNoticeRepository extends JpaRepository<CustomerDeliveryNotice, Long> {
    boolean existsByEventId(String eventId);
    List<CustomerDeliveryNotice> findByCustomerIdOrderByOccurredAtDesc(Long customerId);
}
