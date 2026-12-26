package com.example.deliveryservice.repository;

import com.example.deliveryservice.entity.Delivery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findByTrackingCode(String trackingCode);
    List<Delivery> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<Delivery> findByStatusOrderByCreatedAtAsc(String status);
    boolean existsByServiceTypeId(Long serviceTypeId);

    @Query("""
            SELECT d FROM Delivery d
            WHERE (:status IS NULL OR :status = '' OR d.status = :status)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(d.trackingCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(d.customerName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(d.receiverName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(d.receiverPhone) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Delivery> search(
            @Param("keyword") String keyword,
            @Param("status") String status,
            Pageable pageable);
}
