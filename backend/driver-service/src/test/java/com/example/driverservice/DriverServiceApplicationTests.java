package com.example.driverservice;

import com.example.driverservice.dto.DriverRequest;
import com.example.driverservice.entity.Driver;
import com.example.driverservice.exception.BadRequestException;
import com.example.driverservice.repository.DriverRepository;
import com.example.driverservice.service.DriverService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DriverServiceApplicationTests {

    @Mock
    private DriverRepository repository;

    @InjectMocks
    private DriverService service;

    @Test
    void createDriverNormalizesFields() {
        when(repository.existsByPhone("0931000199")).thenReturn(false);
        when(repository.existsByLicenseNumber("B2-790199")).thenReturn(false);
        when(repository.save(any(Driver.class))).thenAnswer(inv -> {
            Driver d = inv.getArgument(0);
            d.setId(7L);
            return d;
        });

        DriverRequest req = new DriverRequest(
                "Trương Quốc Huy", "0931000199", "b2-790199", "motorbike", "59x3-66889", "TP. Hồ Chí Minh", "available"
        );
        var res = service.create(req);
        assertEquals(7L, res.id());
        assertEquals("B2-790199", res.licenseNumber());
        assertEquals("MOTORBIKE", res.vehicleType());
        assertEquals("AVAILABLE", res.status());
    }

    @Test
    void createDriverRejectsDuplicatePhone() {
        when(repository.existsByPhone("0931000101")).thenReturn(true);
        DriverRequest req = new DriverRequest(
                "Test", "0931000101", "B2-999", "MOTORBIKE", "59X3-11111", "HCM", "AVAILABLE"
        );
        assertThrows(BadRequestException.class, () -> service.create(req));
    }
}
