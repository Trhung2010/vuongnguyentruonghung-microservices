package com.example.driverservice.repository;

import com.example.driverservice.entity.Driver;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DriverRepository extends JpaRepository<Driver, Long> {

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    boolean existsByLicenseNumber(String licenseNumber);

    boolean existsByLicenseNumberAndIdNot(String licenseNumber, Long id);

    List<Driver> findByStatusOrderByFullNameAsc(String status);

    @Query("""
            SELECT d FROM Driver d
            WHERE (:status IS NULL OR :status = '' OR d.status = :status)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(d.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(d.phone) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(d.vehiclePlate) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(d.zone) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Driver> search(
            @Param("keyword") String keyword,
            @Param("status") String status,
            Pageable pageable);
}
