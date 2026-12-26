package com.example.driverservice.service;

import com.example.driverservice.dto.DriverRequest;
import com.example.driverservice.dto.DriverResponse;
import com.example.driverservice.dto.DriverStatusRequest;
import com.example.driverservice.dto.PageResponse;
import com.example.driverservice.entity.Driver;
import com.example.driverservice.exception.BadRequestException;
import com.example.driverservice.exception.ResourceNotFoundException;
import com.example.driverservice.repository.DriverRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DriverService {

    private static final Logger log = LoggerFactory.getLogger(DriverService.class);
    private final DriverRepository repository;

    public DriverService(DriverRepository repository) {
        this.repository = repository;
    }

    private DriverResponse toResponse(Driver driver) {
        return new DriverResponse(
                driver.getId(),
                driver.getFullName(),
                driver.getPhone(),
                driver.getLicenseNumber(),
                driver.getVehicleType(),
                driver.getVehiclePlate(),
                driver.getZone(),
                driver.getStatus(),
                driver.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<DriverResponse> getAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DriverResponse> getAvailableDrivers() {
        return repository.findByStatusOrderByFullNameAsc("AVAILABLE")
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<DriverResponse> search(String keyword, String status, int page, int size) {
        Page<Driver> result = repository.search(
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
    public DriverResponse getById(Long id) {
        Driver driver = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài xế với ID: " + id));
        return toResponse(driver);
    }

    @Transactional
    public DriverResponse create(DriverRequest request) {
        String phone = request.phone().trim();
        String license = request.licenseNumber().trim().toUpperCase();

        if (repository.existsByPhone(phone)) {
            throw new BadRequestException("Số điện thoại tài xế đã tồn tại: " + phone);
        }
        if (repository.existsByLicenseNumber(license)) {
            throw new BadRequestException("Số GPLX đã tồn tại: " + license);
        }

        Driver driver = new Driver();
        driver.setFullName(request.fullName().trim());
        driver.setPhone(phone);
        driver.setLicenseNumber(license);
        driver.setVehicleType(request.vehicleType().trim().toUpperCase());
        driver.setVehiclePlate(request.vehiclePlate().trim().toUpperCase());
        driver.setZone(request.zone().trim());
        driver.setStatus(request.status() != null && !request.status().isBlank() ? request.status().trim().toUpperCase() : "AVAILABLE");

        Driver saved = repository.save(driver);
        log.info("Created driver id={} name={} plate={}", saved.getId(), saved.getFullName(), saved.getVehiclePlate());
        return toResponse(saved);
    }

    @Transactional
    public DriverResponse update(Long id, DriverRequest request) {
        Driver driver = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài xế với ID: " + id));

        String phone = request.phone().trim();
        String license = request.licenseNumber().trim().toUpperCase();

        if (repository.existsByPhoneAndIdNot(phone, id)) {
            throw new BadRequestException("Số điện thoại đã được tài xế khác sử dụng: " + phone);
        }
        if (repository.existsByLicenseNumberAndIdNot(license, id)) {
            throw new BadRequestException("Số GPLX đã được tài xế khác sử dụng: " + license);
        }

        driver.setFullName(request.fullName().trim());
        driver.setPhone(phone);
        driver.setLicenseNumber(license);
        driver.setVehicleType(request.vehicleType().trim().toUpperCase());
        driver.setVehiclePlate(request.vehiclePlate().trim().toUpperCase());
        driver.setZone(request.zone().trim());
        if (request.status() != null && !request.status().isBlank()) {
            driver.setStatus(request.status().trim().toUpperCase());
        }

        Driver saved = repository.save(driver);
        log.info("Updated driver id={} status={}", saved.getId(), saved.getStatus());
        return toResponse(saved);
    }

    @Transactional
    public DriverResponse updateStatus(Long id, DriverStatusRequest request) {
        Driver driver = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài xế với ID: " + id));
        driver.setStatus(request.status().trim().toUpperCase());
        Driver saved = repository.save(driver);
        log.info("Updated driver status id={} status={}", saved.getId(), saved.getStatus());
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Driver driver = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài xế với ID: " + id));
        repository.delete(driver);
        log.info("Deleted driver id={}", id);
    }
}
