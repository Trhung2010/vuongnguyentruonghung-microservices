package com.example.assignmentservice;

import com.example.assignmentservice.client.DeliveryClient;
import com.example.assignmentservice.client.DriverClient;
import com.example.assignmentservice.dto.AssignmentRequest;
import com.example.assignmentservice.dto.DeliveryAssignedEvent;
import com.example.assignmentservice.dto.DeliveryCreatedEvent;
import com.example.assignmentservice.dto.DeliveryResponse;
import com.example.assignmentservice.dto.DriverResponse;
import com.example.assignmentservice.entity.DeliveryAssignment;
import com.example.assignmentservice.exception.BadRequestException;
import com.example.assignmentservice.messaging.AssignmentEventConsumer;
import com.example.assignmentservice.messaging.AssignmentEventProducer;
import com.example.assignmentservice.repository.DeliveryAssignmentRepository;
import com.example.assignmentservice.repository.ProcessedEventRepository;
import com.example.assignmentservice.service.AssignmentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceApplicationTests {

    @Mock
    private DeliveryAssignmentRepository assignmentRepository;

    @Mock
    private ProcessedEventRepository processedEventRepository;

    @Mock
    private DeliveryClient deliveryClient;

    @Mock
    private DriverClient driverClient;

    @Mock
    private AssignmentEventProducer eventProducer;

    @InjectMocks
    private AssignmentService assignmentService;

    @Test
    void createOrAssignUpdatesDriverBusyAndPublishesEvent() {
        DeliveryResponse delivery = new DeliveryResponse(
                4L, "DLV-261128-D40004", 4L, "Phạm Minh Dung", "0901234564",
                "210 Điện Biên Phủ", "Trương Kiên", "0912345604", "33 Lê Duẩn",
                new BigDecimal("51000"), new BigDecimal("890000"), new BigDecimal("941000"),
                "PENDING", LocalDateTime.now()
        );
        DriverResponse driver = new DriverResponse(
                1L, "Nguyễn Minh Khôi", "0931000101", "MOTORBIKE", "59X3-11223", "TP. Hồ Chí Minh", "AVAILABLE"
        );

        when(deliveryClient.getById(4L)).thenReturn(delivery);
        when(driverClient.getById(1L)).thenReturn(driver);
        when(assignmentRepository.findByDeliveryId(4L)).thenReturn(Optional.empty());
        when(assignmentRepository.save(any(DeliveryAssignment.class))).thenAnswer(inv -> {
            DeliveryAssignment a = inv.getArgument(0);
            a.setId(15L);
            return a;
        });

        var res = assignmentService.createOrAssign(new AssignmentRequest(4L, 1L, "Ưu tiên"));
        assertEquals("ASSIGNED", res.status());
        assertEquals("Nguyễn Minh Khôi", res.driverName());
        verify(driverClient).updateStatus(1L, "BUSY");
        verify(eventProducer).sendDeliveryAssignedEvent(any(DeliveryAssignedEvent.class));
    }

    @Test
    void createOrAssignRejectsBusyDriver() {
        DeliveryResponse delivery = new DeliveryResponse(
                4L, "DLV-261128-D40004", 4L, "Dung", "0901234564",
                "A", "B", "0912345604", "C",
                BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN, "PENDING", LocalDateTime.now()
        );
        DriverResponse busyDriver = new DriverResponse(
                2L, "Bảo", "0931000102", "VAN", "51D-45678", "HCM", "BUSY"
        );

        when(deliveryClient.getById(4L)).thenReturn(delivery);
        when(driverClient.getById(2L)).thenReturn(busyDriver);

        assertThrows(BadRequestException.class,
                () -> assignmentService.createOrAssign(new AssignmentRequest(4L, 2L, null)));
    }

    @Test
    void consumerIgnoresDuplicateEventAndRejectsInvalidPayload() {
        AssignmentEventConsumer consumer = new AssignmentEventConsumer(
                assignmentRepository, processedEventRepository, driverClient
        );

        DeliveryCreatedEvent duplicate = new DeliveryCreatedEvent(
                "evt-1", 4L, "DLV-1", 1L, "An", "A", "B",
                BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN, LocalDateTime.now()
        );
        when(processedEventRepository.existsByEventId("evt-1")).thenReturn(true);
        consumer.handleDeliveryCreated(duplicate);
        verify(assignmentRepository, never()).save(any());

        DeliveryCreatedEvent invalid = new DeliveryCreatedEvent(
                "evt-2", null, "", 1L, "An", "A", "B",
                BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN, LocalDateTime.now()
        );
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> consumer.handleDeliveryCreated(invalid));
    }
}
