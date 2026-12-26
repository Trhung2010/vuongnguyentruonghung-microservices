package com.example.customerservice.service;

import com.example.customerservice.dto.CustomerAddressResponse;
import com.example.customerservice.dto.CustomerRequest;
import com.example.customerservice.dto.CustomerResponse;
import com.example.customerservice.dto.PageResponse;
import com.example.customerservice.entity.Customer;
import com.example.customerservice.entity.CustomerAddress;
import com.example.customerservice.exception.BadRequestException;
import com.example.customerservice.exception.ResourceNotFoundException;
import com.example.customerservice.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);
    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public static CustomerAddressResponse toAddressResponse(CustomerAddress address) {
        StringBuilder fullAddress = new StringBuilder(address.getStreetAddress());
        if (address.getWard() != null && !address.getWard().isBlank()) {
            fullAddress.append(", ").append(address.getWard());
        }
        if (address.getDistrict() != null && !address.getDistrict().isBlank()) {
            fullAddress.append(", ").append(address.getDistrict());
        }
        fullAddress.append(", ").append(address.getCity());

        return new CustomerAddressResponse(
                address.getId(),
                address.getCustomer().getId(),
                address.getCustomer().getFullName(),
                address.getLabel(),
                address.getRecipientName(),
                address.getRecipientPhone(),
                address.getStreetAddress(),
                address.getWard(),
                address.getDistrict(),
                address.getCity(),
                fullAddress.toString(),
                address.getIsDefault()
        );
    }

    private CustomerResponse toResponse(Customer customer) {
        List<CustomerAddressResponse> addresses = customer.getAddresses()
                .stream()
                .map(CustomerService::toAddressResponse)
                .toList();

        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getPhone(),
                customer.getEmail(),
                customer.getStatus(),
                customer.getCreatedAt(),
                addresses
        );
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> search(String keyword, String status, int page, int size) {
        Page<Customer> result = repository.search(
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
    public CustomerResponse getById(Long id) {
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng với ID: " + id));
        return toResponse(customer);
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        if (repository.existsByPhone(request.phone())) {
            throw new BadRequestException("Số điện thoại đã tồn tại: " + request.phone());
        }
        Customer customer = new Customer();
        customer.setFullName(request.fullName().trim());
        customer.setPhone(request.phone().trim());
        customer.setEmail(request.email() != null && !request.email().isBlank() ? request.email().trim() : null);
        customer.setStatus(request.status() != null && !request.status().isBlank() ? request.status() : "ACTIVE");

        Customer saved = repository.save(customer);
        log.info("Created customer id={} phone={}", saved.getId(), saved.getPhone());
        return toResponse(saved);
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng với ID: " + id));

        if (repository.existsByPhoneAndIdNot(request.phone(), id)) {
            throw new BadRequestException("Số điện thoại đã được khách hàng khác sử dụng: " + request.phone());
        }

        customer.setFullName(request.fullName().trim());
        customer.setPhone(request.phone().trim());
        customer.setEmail(request.email() != null && !request.email().isBlank() ? request.email().trim() : null);
        if (request.status() != null && !request.status().isBlank()) {
            customer.setStatus(request.status());
        }

        Customer saved = repository.save(customer);
        log.info("Updated customer id={} status={}", saved.getId(), saved.getStatus());
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng với ID: " + id));
        repository.delete(customer);
        log.info("Deleted customer id={}", id);
    }
}
