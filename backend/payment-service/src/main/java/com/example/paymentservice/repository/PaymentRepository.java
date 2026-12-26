package com.example.paymentservice.repository;

import com.example.paymentservice.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByDeliveryId(Long deliveryId);

    boolean existsByDeliveryId(Long deliveryId);

    @Query("""
            SELECT p FROM Payment p
            WHERE (:status IS NULL OR :status = '' OR p.status = :status)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(p.paymentCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(p.trackingCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(p.customerName) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Payment> search(
            @Param("keyword") String keyword,
            @Param("status") String status,
            Pageable pageable);
}
