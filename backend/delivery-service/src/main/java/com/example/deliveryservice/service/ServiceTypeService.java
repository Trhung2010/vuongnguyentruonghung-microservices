package com.example.deliveryservice.service;

import com.example.deliveryservice.dto.ServiceTypeRequest;
import com.example.deliveryservice.dto.ServiceTypeResponse;
import com.example.deliveryservice.entity.ServiceType;
import com.example.deliveryservice.exception.BadRequestException;
import com.example.deliveryservice.exception.ResourceNotFoundException;
import com.example.deliveryservice.repository.DeliveryRepository;
import com.example.deliveryservice.repository.ServiceTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServiceTypeService {

    private final ServiceTypeRepository repository;
    private final DeliveryRepository deliveryRepository;

    public ServiceTypeService(ServiceTypeRepository repository, DeliveryRepository deliveryRepository) {
        this.repository = repository;
        this.deliveryRepository = deliveryRepository;
    }

    private ServiceTypeResponse toResponse(ServiceType serviceType) {
        return new ServiceTypeResponse(
                serviceType.getId(),
                serviceType.getCode(),
                serviceType.getName(),
                serviceType.getDescription(),
                serviceType.getBaseFee(),
                serviceType.getFeePerKg(),
                serviceType.getEstimatedHours(),
                serviceType.getActive()
        );
    }

    @Transactional(readOnly = true)
    public List<ServiceTypeResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ServiceTypeResponse getById(Long id) {
        ServiceType serviceType = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói dịch vụ với ID: " + id));
        return toResponse(serviceType);
    }

    @Transactional
    public ServiceTypeResponse create(ServiceTypeRequest request) {
        String normalizedCode = request.code().trim().toUpperCase();
        if (repository.existsByCode(normalizedCode)) {
            throw new BadRequestException("Mã dịch vụ đã tồn tại: " + normalizedCode);
        }

        ServiceType serviceType = new ServiceType();
        applyFields(serviceType, request, normalizedCode);
        return toResponse(repository.save(serviceType));
    }

    @Transactional
    public ServiceTypeResponse update(Long id, ServiceTypeRequest request) {
        ServiceType serviceType = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói dịch vụ với ID: " + id));

        String normalizedCode = request.code().trim().toUpperCase();
        if (repository.existsByCodeAndIdNot(normalizedCode, id)) {
            throw new BadRequestException("Mã dịch vụ đã được sử dụng: " + normalizedCode);
        }

        applyFields(serviceType, request, normalizedCode);
        return toResponse(repository.save(serviceType));
    }

    @Transactional
    public void delete(Long id) {
        ServiceType serviceType = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói dịch vụ với ID: " + id));
        if (deliveryRepository.existsByServiceTypeId(id)) {
            throw new BadRequestException("Không thể xóa gói dịch vụ đang được sử dụng bởi đơn giao hàng");
        }
        repository.delete(serviceType);
    }

    private void applyFields(ServiceType serviceType, ServiceTypeRequest request, String normalizedCode) {
        serviceType.setCode(normalizedCode);
        serviceType.setName(request.name().trim());
        serviceType.setDescription(request.description() != null ? request.description().trim() : null);
        serviceType.setBaseFee(request.baseFee());
        serviceType.setFeePerKg(request.feePerKg());
        serviceType.setEstimatedHours(request.estimatedHours());
        serviceType.setActive(request.active() != null ? request.active() : true);
    }
}
