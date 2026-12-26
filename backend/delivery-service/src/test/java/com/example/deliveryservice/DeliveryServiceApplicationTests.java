package com.example.deliveryservice;

import com.example.deliveryservice.client.CustomerClient;
import com.example.deliveryservice.dto.CustomerResponse;
import com.example.deliveryservice.dto.DeliveryCreatedEvent;
import com.example.deliveryservice.dto.DeliveryRequest;
import com.example.deliveryservice.entity.Delivery;
import com.example.deliveryservice.entity.ServiceType;
import com.example.deliveryservice.exception.BadRequestException;
import com.example.deliveryservice.messaging.DeliveryEventProducer;
import com.example.deliveryservice.repository.DeliveryRepository;
import com.example.deliveryservice.repository.ServiceTypeRepository;
import com.example.deliveryservice.service.DeliveryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeliveryServiceApplicationTests {

    @Mock
    private DeliveryRepository deliveryRepository;

    @Mock
    private ServiceTypeRepository serviceTypeRepository;

    @Mock
    private CustomerClient customerClient;

    @Mock
    private DeliveryEventProducer eventProducer;

    @InjectMocks
    private DeliveryService deliveryService;

    @Test
    void createDeliveryPublishesRabbitMqEventAndCalculatesFee() {
        ServiceType st = new ServiceType();
        st.setId(1L);
        st.setCode("FAST");
        st.setName("Giao hàng Nhanh");
        st.setBaseFee(new BigDecimal("35000"));
        st.setFeePerKg(new BigDecimal("8000"));
        st.setEstimatedHours(36);
        st.setActive(true);

        CustomerResponse customer = new CustomerResponse(
                1L, "Nguyễn Văn An", "0901234561", "an@gmail.com", "ACTIVE", List.of()
        );

        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(st));
        when(customerClient.getById(1L)).thenReturn(customer);
        when(deliveryRepository.save(any(Delivery.class))).thenAnswer(inv -> {
            Delivery d = inv.getArgument(0);
            d.setId(99L);
            return d;
        });

        DeliveryRequest req = new DeliveryRequest(
                1L, null, 1L, "12 Nguyễn Huệ, Q1", "Lê Tâm", "0912345678",
                "250 CMT8, Q3", "Linh kiện", new BigDecimal("2.0"), new BigDecimal("100000"), "Gấp"
        );

        var res = deliveryService.createDelivery(req);
        assertEquals(new BigDecimal("51000"), res.shippingFee());
        assertEquals(new BigDecimal("151000"), res.totalAmount());
        assertEquals("PENDING", res.status());
        verify(eventProducer).sendDeliveryCreatedEvent(any(DeliveryCreatedEvent.class));
    }

    @Test
    void createDeliveryRejectsInactiveCustomer() {
        ServiceType st = new ServiceType();
        st.setId(1L);
        st.setActive(true);

        CustomerResponse inactive = new CustomerResponse(
                6L, "Khách khóa", "0901234566", null, "INACTIVE", List.of()
        );

        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(st));
        when(customerClient.getById(6L)).thenReturn(inactive);

        DeliveryRequest req = new DeliveryRequest(
                6L, null, 1L, "12 Nguyễn Huệ", "Lê Tâm", "0912345678",
                "250 CMT8", null, new BigDecimal("1.0"), BigDecimal.ZERO, null
        );

        assertThrows(BadRequestException.class, () -> deliveryService.createDelivery(req));
    }
}
