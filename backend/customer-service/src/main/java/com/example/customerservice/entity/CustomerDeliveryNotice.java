package com.example.customerservice.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_delivery_notices",
       uniqueConstraints = @UniqueConstraint(name = "uk_delivery_notice_event", columnNames = "event_id"))
public class CustomerDeliveryNotice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, length = 36)
    private String eventId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "delivery_id", nullable = false)
    private Long deliveryId;

    @Column(name = "tracking_code", nullable = false, length = 40)
    private String trackingCode;

    @Column(name = "receiver_name", nullable = false, length = 120)
    private String receiverName;

    @Column(name = "delivery_address", nullable = false, length = 255)
    private String deliveryAddress;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;

    protected CustomerDeliveryNotice() {}

    public CustomerDeliveryNotice(String eventId, Long customerId, Long deliveryId,
            String trackingCode, String receiverName, String deliveryAddress,
            BigDecimal totalAmount, LocalDateTime occurredAt) {
        this.eventId = eventId;
        this.customerId = customerId;
        this.deliveryId = deliveryId;
        this.trackingCode = trackingCode;
        this.receiverName = receiverName;
        this.deliveryAddress = deliveryAddress;
        this.totalAmount = totalAmount;
        this.occurredAt = occurredAt;
    }

    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public Long getCustomerId() { return customerId; }
    public Long getDeliveryId() { return deliveryId; }
    public String getTrackingCode() { return trackingCode; }
    public String getReceiverName() { return receiverName; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
}
