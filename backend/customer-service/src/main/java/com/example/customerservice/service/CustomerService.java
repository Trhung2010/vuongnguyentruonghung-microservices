package com.example.customerservice.service;

import com.example.customerservice.dto.CustomerAddressResponse;
import com.example.customerservice.dto.CustomerRequest;
import com.example.customerservice.dto.CustomerResponse;
import com.example.customerservice.entity.Customer;
import com.example.customerservice.entity.CustomerAddress;
import com.example.customerservice.exception.BadRequestException;
import com.example.customerservice.exception.ResourceNotFoundException;
import com.example.customerservice.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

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

        return toResponse(repository.save(customer));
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

        return toResponse(repository.save(customer));
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng với ID: " + id));
        repository.delete(customer);
    }
}
