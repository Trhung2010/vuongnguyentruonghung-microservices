package com.example.assignmentservice.config;

import com.example.assignmentservice.entity.DeliveryAssignment;
import com.example.assignmentservice.repository.DeliveryAssignmentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner seedAssignmentData(DeliveryAssignmentRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }

            repository.saveAll(List.of(
                    createAssignment(1L, "DLV-261128-A10001", 1L, "Nguyễn Minh Khôi", "0931000101", "59X3-11223",
                            "12 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh",
                            "250 Cách Mạng Tháng 8, Quận 3, TP. Hồ Chí Minh",
                            "COMPLETED", "Đã giao thành công", LocalDateTime.now().minusDays(2)),
                    createAssignment(2L, "DLV-261128-B20002", 2L, "Trần Quốc Bảo", "0931000102", "51D-45678",
                            "128 Võ Văn Tần, Phường 6, Quận 3, TP. Hồ Chí Minh",
                            "72 Nguyễn Trãi, Quận 5, TP. Hồ Chí Minh",
                            "IN_TRANSIT", "Tài xế đang trên tuyến giao", LocalDateTime.now().minusHours(5)),
                    createAssignment(3L, "DLV-261128-C30003", 3L, "Lê Thành Đạt", "0931000103", "29H1-77889",
                            "88 Trần Duy Hưng, Phường Trung Hòa, Quận Cầu Giấy, Hà Nội",
                            "15 Láng Hạ, Quận Ba Đình, Hà Nội",
                            "ASSIGNED", "Đã tiếp nhận phân công", LocalDateTime.now().minusHours(2)),
                    createAssignment(4L, "DLV-261128-D40004", null, null, null, null,
                            "210 Điện Biên Phủ, Phường Chính Gián, Quận Thanh Khê, Đà Nẵng",
                            "33 Lê Duẩn, Quận Hải Châu, Đà Nẵng",
                            "WAITING_ASSIGNMENT", "Chờ điều phối tài xế", null),
                    createAssignment(5L, "DLV-261128-E50005", null, null, null, null,
                            "15 Võ Văn Ngân, Phường Linh Chiểu, TP. Thủ Đức, TP. Hồ Chí Minh",
                            "102 Kha Vạn Cân, TP. Thủ Đức, TP. Hồ Chí Minh",
                            "WAITING_ASSIGNMENT", "Chờ điều phối tài xế", null)
            ));
        };
    }

    private DeliveryAssignment createAssignment(
            Long deliveryId, String trackingCode, Long driverId, String driverName,
            String driverPhone, String vehiclePlate, String pickupAddress, String deliveryAddress,
            String status, String note, LocalDateTime assignedAt) {
        DeliveryAssignment a = new DeliveryAssignment();
        a.setDeliveryId(deliveryId);
        a.setTrackingCode(trackingCode);
        a.setDriverId(driverId);
        a.setDriverName(driverName);
        a.setDriverPhone(driverPhone);
        a.setVehiclePlate(vehiclePlate);
        a.setPickupAddress(pickupAddress);
        a.setDeliveryAddress(deliveryAddress);
        a.setStatus(status);
        a.setNote(note);
        a.setAssignedAt(assignedAt);
        return a;
    }
}
