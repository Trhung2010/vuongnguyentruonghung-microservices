package com.example.deliveryservice.service;

import com.example.deliveryservice.client.CustomerClient;
import com.example.deliveryservice.dto.*;
import com.example.deliveryservice.entity.Delivery;
import com.example.deliveryservice.entity.ServiceType;
import com.example.deliveryservice.exception.BadRequestException;
import com.example.deliveryservice.exception.ResourceNotFoundException;
import com.example.deliveryservice.repository.DeliveryRepository;
import com.example.deliveryservice.repository.ServiceTypeRepository;
import com.example.deliveryservice.messaging.DeliveryEventProducer;
import com.example.shared.messaging.DeliveryCreatedEvent;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final CustomerClient customerClient;
    private final DeliveryEventProducer deliveryEventProducer;

    public DeliveryService(
            DeliveryRepository deliveryRepository,
            ServiceTypeRepository serviceTypeRepository,
            CustomerClient customerClient,
            DeliveryEventProducer deliveryEventProducer) {
        this.deliveryRepository = deliveryRepository;
        this.serviceTypeRepository = serviceTypeRepository;
        this.customerClient = customerClient;
        this.deliveryEventProducer = deliveryEventProducer;
    }

    public CustomerResponse getCustomerInfo(Long customerId) {
        return customerClient.getById(customerId);
    }

    @Transactional(readOnly = true)
    public List<DeliveryResponse> getAll() {
        return deliveryRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DeliveryResponse getById(Long id) {
        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn giao hàng với ID: " + id));
        return toResponse(delivery);
    }

    @Transactional(readOnly = true)
    public DeliveryResponse getByTrackingCode(String trackingCode) {
        Delivery delivery = deliveryRepository.findByTrackingCode(trackingCode.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vận đơn có mã: " + trackingCode));
        return toResponse(delivery);
    }

    @Transactional(readOnly = true)
    public List<DeliveryResponse> getByCustomerId(Long customerId) {
        return deliveryRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public DeliveryResponse createDelivery(DeliveryRequest request) {
        // 1. Kiem tra goi dich vu van chuyen
        ServiceType serviceType = serviceTypeRepository.findById(request.serviceTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói dịch vụ với ID: " + request.serviceTypeId()));
        if (!Boolean.TRUE.equals(serviceType.getActive())) {
            throw new BadRequestException("Gói dịch vụ vận chuyển hiện đang ngừng phục vụ: " + serviceType.getName());
        }

        // 2. Goi Customer Service qua RestClient de kiem tra thong tin khach hang
        CustomerResponse customer = customerClient.getById(request.customerId());
        if (customer == null) {
            throw new ResourceNotFoundException("Không tìm thấy khách hàng với ID: " + request.customerId());
        }
        if (!"ACTIVE".equalsIgnoreCase(customer.status())) {
            throw new BadRequestException("Khách hàng đang bị tạm khóa, không thể tạo đơn giao hàng");
        }

        // 3. Xac dinh dia chi lay hang
        String resolvedPickupAddress = resolvePickupAddress(request, customer);

        // 4. Tinh phi van chuyen va tong tien
        BigDecimal shippingFee = calculateShippingFee(serviceType, request.weightKg());
        BigDecimal totalAmount = shippingFee.add(request.codAmount());

        // 5. Tao va luu don giao hang
        Delivery delivery = new Delivery();
        delivery.setTrackingCode(generateTrackingCode());
        delivery.setCustomerId(customer.id());
        delivery.setCustomerName(customer.fullName());
        delivery.setCustomerPhone(customer.phone());
        delivery.setPickupAddress(resolvedPickupAddress);
        delivery.setReceiverName(request.receiverName().trim());
        delivery.setReceiverPhone(request.receiverPhone().trim());
        delivery.setDeliveryAddress(request.deliveryAddress().trim());
        delivery.setPackageDescription(request.packageDescription() != null ? request.packageDescription().trim() : null);
        delivery.setWeightKg(request.weightKg());
        delivery.setCodAmount(request.codAmount());
        delivery.setShippingFee(shippingFee);
        delivery.setTotalAmount(totalAmount);
        delivery.setStatus("PENDING");
        delivery.setNote(request.note() != null ? request.note().trim() : null);
        delivery.setServiceType(serviceType);

        Delivery savedDelivery = deliveryRepository.save(delivery);
        DeliveryResponse response = toResponse(savedDelivery);

        // Gửi sự kiện sau khi đã có ID vận đơn; Customer Service xử lý độc lập qua RabbitMQ.
        deliveryEventProducer.publish(new DeliveryCreatedEvent(
                UUID.randomUUID().toString(),
                savedDelivery.getCustomerId(),
                savedDelivery.getId(),
                savedDelivery.getTrackingCode(),
                savedDelivery.getReceiverName(),
                savedDelivery.getDeliveryAddress(),
                savedDelivery.getTotalAmount(),
                LocalDateTime.now()
        ));

        return response;
    }

    @Transactional
    public DeliveryResponse updateDelivery(Long id, DeliveryRequest request) {
        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn giao hàng với ID: " + id));

        ServiceType serviceType = serviceTypeRepository.findById(request.serviceTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy gói dịch vụ với ID: " + request.serviceTypeId()));

        CustomerResponse customer = customerClient.getById(request.customerId());
        if (customer == null) {
            throw new ResourceNotFoundException("Không tìm thấy khách hàng với ID: " + request.customerId());
        }

        String resolvedPickupAddress = resolvePickupAddress(request, customer);
        BigDecimal shippingFee = calculateShippingFee(serviceType, request.weightKg());
        BigDecimal totalAmount = shippingFee.add(request.codAmount());

        delivery.setCustomerId(customer.id());
        delivery.setCustomerName(customer.fullName());
        delivery.setCustomerPhone(customer.phone());
        delivery.setPickupAddress(resolvedPickupAddress);
        delivery.setReceiverName(request.receiverName().trim());
        delivery.setReceiverPhone(request.receiverPhone().trim());
        delivery.setDeliveryAddress(request.deliveryAddress().trim());
        delivery.setPackageDescription(request.packageDescription() != null ? request.packageDescription().trim() : null);
        delivery.setWeightKg(request.weightKg());
        delivery.setCodAmount(request.codAmount());
        delivery.setShippingFee(shippingFee);
        delivery.setTotalAmount(totalAmount);
        delivery.setNote(request.note() != null ? request.note().trim() : null);
        delivery.setServiceType(serviceType);

        return toResponse(deliveryRepository.save(delivery));
    }

    @Transactional
    public DeliveryResponse updateStatus(Long id, DeliveryStatusRequest request) {
        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn giao hàng với ID: " + id));
        delivery.setStatus(request.status());
        return toResponse(deliveryRepository.save(delivery));
    }

    @Transactional
    public void delete(Long id) {
        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn giao hàng với ID: " + id));
        // Hủy mềm: giữ lại vận đơn để tra cứu lịch sử và đối soát.
        delivery.setStatus("CANCELLED");
        deliveryRepository.save(delivery);
    }

    private String resolvePickupAddress(DeliveryRequest request, CustomerResponse customer) {
        if (request.customerAddressId() != null) {
            CustomerAddressResponse addr = customerClient.getAddressById(request.customerAddressId());
            if (addr == null || !addr.customerId().equals(customer.id())) {
                throw new BadRequestException("Địa chỉ lấy hàng không thuộc về khách hàng đã chọn");
            }
            return addr.fullAddress();
        }
        if (request.pickupAddress() != null && !request.pickupAddress().isBlank()) {
            return request.pickupAddress().trim();
        }
        if (customer.addresses() != null && !customer.addresses().isEmpty()) {
            return customer.addresses().stream()
                    .filter(a -> Boolean.TRUE.equals(a.isDefault()))
                    .findFirst()
                    .orElse(customer.addresses().get(0))
                    .fullAddress();
        }
        throw new BadRequestException("Vui lòng cung cấp địa chỉ lấy hàng");
    }

    private BigDecimal calculateShippingFee(ServiceType serviceType, BigDecimal weightKg) {
        return serviceType.getBaseFee()
                .add(serviceType.getFeePerKg().multiply(weightKg))
                .setScale(0, RoundingMode.HALF_UP);
    }

    private String generateTrackingCode() {
        String datePart = DateTimeFormatter.ofPattern("yyMMdd").format(LocalDateTime.now());
        String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "DLV-" + datePart + "-" + randomPart;
    }

    private DeliveryResponse toResponse(Delivery delivery) {
        return new DeliveryResponse(
                delivery.getId(),
                delivery.getTrackingCode(),
                delivery.getCustomerId(),
                delivery.getCustomerName(),
                delivery.getCustomerPhone(),
                delivery.getPickupAddress(),
                delivery.getReceiverName(),
                delivery.getReceiverPhone(),
                delivery.getDeliveryAddress(),
                delivery.getPackageDescription(),
                delivery.getWeightKg(),
                delivery.getCodAmount(),
                delivery.getShippingFee(),
                delivery.getTotalAmount(),
                delivery.getStatus(),
                delivery.getNote(),
                delivery.getCreatedAt(),
                delivery.getServiceType().getId(),
                delivery.getServiceType().getCode(),
                delivery.getServiceType().getName(),
                delivery.getServiceType().getEstimatedHours()
        );
    }
}
