package com.example.assignmentservice.client;

import com.example.assignmentservice.dto.DriverResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class DriverClient {

    private final RestClient restClient;

    public DriverClient(
            RestClient.Builder builder,
            @Value("${services.driver.url}") String url) {
        this.restClient = builder
                .baseUrl(url)
                .build();
    }

    public DriverResponse getById(Long id) {
        return restClient.get()
                .uri("/api/drivers/{id}", id)
                .retrieve()
                .body(DriverResponse.class);
    }

    public void updateStatus(Long id, String status) {
        restClient.patch()
                .uri("/api/drivers/{id}/status", id)
                .body(Map.of("status", status))
                .retrieve()
                .toBodilessEntity();
    }
}
