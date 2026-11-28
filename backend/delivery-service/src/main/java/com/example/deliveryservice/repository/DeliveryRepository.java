package com.example.deliveryservice.repository;

import com.example.deliveryservice.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findByTrackingCode(String trackingCode);
    List<Delivery> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    boolean existsByServiceTypeId(Long serviceTypeId);
}
