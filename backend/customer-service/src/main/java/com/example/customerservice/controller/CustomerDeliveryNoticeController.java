package com.example.customerservice.controller;

import com.example.customerservice.entity.CustomerDeliveryNotice;
import com.example.customerservice.service.CustomerDeliveryNoticeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer-delivery-notices")
public class CustomerDeliveryNoticeController {

    private final CustomerDeliveryNoticeService noticeService;

    public CustomerDeliveryNoticeController(CustomerDeliveryNoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @GetMapping("/customer/{customerId}")
    public List<CustomerDeliveryNotice> getByCustomerId(@PathVariable Long customerId) {
        return noticeService.getByCustomerId(customerId);
    }
}
