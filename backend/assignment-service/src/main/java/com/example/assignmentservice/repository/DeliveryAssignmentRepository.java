package com.example.assignmentservice.repository;

import com.example.assignmentservice.entity.DeliveryAssignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DeliveryAssignmentRepository extends JpaRepository<DeliveryAssignment, Long> {

    Optional<DeliveryAssignment> findByDeliveryId(Long deliveryId);

    boolean existsByDeliveryId(Long deliveryId);

    @Query("""
            SELECT a FROM DeliveryAssignment a
            WHERE (:status IS NULL OR :status = '' OR a.status = :status)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(a.trackingCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(a.driverName, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(a.vehiclePlate, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<DeliveryAssignment> search(
            @Param("keyword") String keyword,
            @Param("status") String status,
            Pageable pageable);
}
