package com.example.deliveryservice.config;

import com.example.deliveryservice.entity.Delivery;
import com.example.deliveryservice.entity.ServiceType;
import com.example.deliveryservice.repository.DeliveryRepository;
import com.example.deliveryservice.repository.ServiceTypeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.util.List;

@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner seedDeliveryData(
            ServiceTypeRepository serviceTypeRepository,
            DeliveryRepository deliveryRepository) {
        return args -> {
            if (serviceTypeRepository.count() == 0) {
                ServiceType s1 = createServiceType("STANDARD", "Giao hàng Tiêu chuẩn", "Giao hàng tiết kiệm toàn quốc trong 2–3 ngày", "20000", "5000", 72, true);
                ServiceType s2 = createServiceType("FAST", "Giao hàng Nhanh", "Ưu tiên tuyến nhanh liên tỉnh 24–36 giờ", "35000", "8000", 36, true);
                ServiceType s3 = createServiceType("EXPRESS", "Giao hàng Hỏa tốc", "Giao nội thành trong 4 giờ", "55000", "12000", 4, true);
                ServiceType s4 = createServiceType("SAME_DAY", "Giao trong ngày", "Nhận sáng giao chiều trong khu vực nội thành", "42000", "9000", 12, true);
                ServiceType s5 = createServiceType("HEAVY", "Vận chuyển Hàng nặng", "Dành cho kiện hàng cồng kềnh trên 10kg", "80000", "4000", 96, true);

                serviceTypeRepository.saveAll(List.of(s1, s2, s3, s4, s5));
            }

            if (deliveryRepository.count() == 0) {
                List<ServiceType> types = serviceTypeRepository.findAll();
                if (!types.isEmpty()) {
                    ServiceType standard = types.get(0);
                    ServiceType fast = types.size() > 1 ? types.get(1) : standard;
                    ServiceType express = types.size() > 2 ? types.get(2) : standard;

                    deliveryRepository.saveAll(List.of(
                            createDelivery("DLV-261128-A10001", 1L, "Nguyễn Văn An", "0901234561",
                                    "12 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh",
                                    "Lê Minh Tâm", "0912345601", "250 Cách Mạng Tháng 8, Quận 3, TP. Hồ Chí Minh",
                                    "Quần áo thời trang (2 hộp)", "1.50", "350000", "27500", "377500", "DELIVERED", "Giao giờ hành chính", standard),
                            createDelivery("DLV-261128-B20002", 2L, "Trần Thị Bình", "0901234562",
                                    "128 Võ Văn Tần, Phường 6, Quận 3, TP. Hồ Chí Minh",
                                    "Hoàng Gia Bảo", "0912345602", "72 Nguyễn Trãi, Quận 5, TP. Hồ Chí Minh",
                                    "Phụ kiện điện thoại", "0.80", "520000", "64600", "584600", "IN_TRANSIT", "Gọi trước khi giao 15 phút", express),
                            createDelivery("DLV-261128-C30003", 3L, "Lê Hoàng Cường", "0901234563",
                                    "88 Trần Duy Hưng, Phường Trung Hòa, Quận Cầu Giấy, Hà Nội",
                                    "Ngô Thanh Hà", "0912345603", "15 Láng Hạ, Quận Ba Đình, Hà Nội",
                                    "Tài liệu hợp đồng", "0.50", "0", "39000", "39000", "CONFIRMED", "Hồ sơ quan trọng", fast),
                            createDelivery("DLV-261128-D40004", 4L, "Phạm Minh Dung", "0901234564",
                                    "210 Điện Biên Phủ, Phường Chính Gián, Quận Thanh Khê, Đà Nẵng",
                                    "Trương Văn Kiên", "0912345604", "33 Lê Duẩn, Quận Hải Châu, Đà Nẵng",
                                    "Mỹ phẩm đóng gói chống sốc", "2.00", "890000", "51000", "941000", "PENDING", "Hàng dễ vỡ", fast),
                            createDelivery("DLV-261128-E50005", 5L, "Võ Quốc Em", "0901234565",
                                    "15 Võ Văn Ngân, Phường Linh Chiểu, TP. Thủ Đức, TP. Hồ Chí Minh",
                                    "Bùi Thị Lan", "0912345605", "102 Kha Vạn Cân, TP. Thủ Đức, TP. Hồ Chí Minh",
                                    "Đồ gia dụng nhỏ", "3.20", "1200000", "36000", "1236000", "PENDING", null, standard)
                    ));
                }
            }
        };
    }

    private ServiceType createServiceType(
            String code, String name, String description,
            String baseFee, String feePerKg, int estimatedHours, boolean active) {
        ServiceType s = new ServiceType();
        s.setCode(code);
        s.setName(name);
        s.setDescription(description);
        s.setBaseFee(new BigDecimal(baseFee));
        s.setFeePerKg(new BigDecimal(feePerKg));
        s.setEstimatedHours(estimatedHours);
        s.setActive(active);
        return s;
    }

    private Delivery createDelivery(
            String trackingCode, Long customerId, String customerName, String customerPhone,
            String pickupAddress, String receiverName, String receiverPhone, String deliveryAddress,
            String packageDescription, String weightKg, String codAmount, String shippingFee,
            String totalAmount, String status, String note, ServiceType serviceType) {
        Delivery d = new Delivery();
        d.setTrackingCode(trackingCode);
        d.setCustomerId(customerId);
        d.setCustomerName(customerName);
        d.setCustomerPhone(customerPhone);
        d.setPickupAddress(pickupAddress);
        d.setReceiverName(receiverName);
        d.setReceiverPhone(receiverPhone);
        d.setDeliveryAddress(deliveryAddress);
        d.setPackageDescription(packageDescription);
        d.setWeightKg(new BigDecimal(weightKg));
        d.setCodAmount(new BigDecimal(codAmount));
        d.setShippingFee(new BigDecimal(shippingFee));
        d.setTotalAmount(new BigDecimal(totalAmount));
        d.setStatus(status);
        d.setNote(note);
        d.setServiceType(serviceType);
        return d;
    }
}
