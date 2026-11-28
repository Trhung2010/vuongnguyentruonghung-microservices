package com.example.customerservice.service;

import com.example.customerservice.dto.CustomerAddressRequest;
import com.example.customerservice.dto.CustomerAddressResponse;
import com.example.customerservice.entity.Customer;
import com.example.customerservice.entity.CustomerAddress;
import com.example.customerservice.exception.ResourceNotFoundException;
import com.example.customerservice.repository.CustomerAddressRepository;
import com.example.customerservice.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerAddressService {

    private final CustomerAddressRepository addressRepository;
    private final CustomerRepository customerRepository;

    public CustomerAddressService(
            CustomerAddressRepository addressRepository,
            CustomerRepository customerRepository) {
        this.addressRepository = addressRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public List<CustomerAddressResponse> getAll() {
        return addressRepository.findAll()
                .stream()
                .map(CustomerService::toAddressResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CustomerAddressResponse> getByCustomerId(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Không tìm thấy khách hàng với ID: " + customerId);
        }
        return addressRepository.findByCustomerId(customerId)
                .stream()
                .map(CustomerService::toAddressResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerAddressResponse getById(Long id) {
        CustomerAddress address = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy địa chỉ với ID: " + id));
        return CustomerService.toAddressResponse(address);
    }

    @Transactional
    public CustomerAddressResponse create(CustomerAddressRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng với ID: " + request.customerId()));

        boolean makeDefault = Boolean.TRUE.equals(request.isDefault());
        if (makeDefault) {
            clearDefaultAddress(customer.getId());
        }

        CustomerAddress address = new CustomerAddress();
        address.setCustomer(customer);
        applyFields(address, request, makeDefault);

        return CustomerService.toAddressResponse(addressRepository.save(address));
    }

    @Transactional
    public CustomerAddressResponse update(Long id, CustomerAddressRequest request) {
        CustomerAddress address = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy địa chỉ với ID: " + id));

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng với ID: " + request.customerId()));

        boolean makeDefault = Boolean.TRUE.equals(request.isDefault());
        if (makeDefault) {
            clearDefaultAddress(customer.getId());
        }

        address.setCustomer(customer);
        applyFields(address, request, makeDefault);

        return CustomerService.toAddressResponse(addressRepository.save(address));
    }

    @Transactional
    public void delete(Long id) {
        CustomerAddress address = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy địa chỉ với ID: " + id));
        addressRepository.delete(address);
    }

    private void clearDefaultAddress(Long customerId) {
        List<CustomerAddress> existing = addressRepository.findByCustomerId(customerId);
        for (CustomerAddress addr : existing) {
            if (Boolean.TRUE.equals(addr.getIsDefault())) {
                addr.setIsDefault(false);
            }
        }
        addressRepository.saveAll(existing);
    }

    private void applyFields(CustomerAddress address, CustomerAddressRequest request, boolean makeDefault) {
        address.setLabel(request.label() != null ? request.label().trim() : null);
        address.setRecipientName(request.recipientName().trim());
        address.setRecipientPhone(request.recipientPhone().trim());
        address.setStreetAddress(request.streetAddress().trim());
        address.setWard(request.ward() != null ? request.ward().trim() : null);
        address.setDistrict(request.district() != null ? request.district().trim() : null);
        address.setCity(request.city().trim());
        address.setIsDefault(makeDefault);
    }
}
