package com.example.driverservice.config;

import com.example.driverservice.entity.Driver;
import com.example.driverservice.repository.DriverRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;

@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner seedDriverData(DriverRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }

            repository.saveAll(List.of(
                    createDriver("Nguyễn Minh Khôi", "0931000101", "B2-790101", "MOTORBIKE", "59X3-11223", "TP. Hồ Chí Minh", "AVAILABLE"),
                    createDriver("Trần Quốc Bảo", "0931000102", "C1-790102", "VAN", "51D-45678", "TP. Hồ Chí Minh", "BUSY"),
                    createDriver("Lê Thành Đạt", "0931000103", "B2-290103", "MOTORBIKE", "29H1-77889", "Hà Nội", "AVAILABLE"),
                    createDriver("Phạm Hoàng Nam", "0931000104", "C1-430104", "TRUCK", "43C-23456", "Đà Nẵng", "AVAILABLE"),
                    createDriver("Huỳnh Tấn Phát", "0931000105", "B2-790105", "MOTORBIKE", "59S2-99001", "TP. Hồ Chí Minh", "AVAILABLE"),
                    createDriver("Đỗ Văn Tùng", "0931000106", "B2-290106", "VAN", "29D-88112", "Hà Nội", "INACTIVE")
            ));
        };
    }

    private Driver createDriver(
            String fullName,
            String phone,
            String licenseNumber,
            String vehicleType,
            String vehiclePlate,
            String zone,
            String status) {
        Driver d = new Driver();
        d.setFullName(fullName);
        d.setPhone(phone);
        d.setLicenseNumber(licenseNumber);
        d.setVehicleType(vehicleType);
        d.setVehiclePlate(vehiclePlate);
        d.setZone(zone);
        d.setStatus(status);
        return d;
    }
}
