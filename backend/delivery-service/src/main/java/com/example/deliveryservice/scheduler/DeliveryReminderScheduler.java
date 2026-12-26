package com.example.deliveryservice.scheduler;

import com.example.deliveryservice.dto.DeliveryReminderEvent;
import com.example.deliveryservice.entity.Delivery;
import com.example.deliveryservice.messaging.DeliveryEventProducer;
import com.example.deliveryservice.repository.DeliveryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
public class DeliveryReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(DeliveryReminderScheduler.class);

    private final DeliveryRepository deliveryRepository;
    private final DeliveryEventProducer eventProducer;

    public DeliveryReminderScheduler(
            DeliveryRepository deliveryRepository,
            DeliveryEventProducer eventProducer) {
        this.deliveryRepository = deliveryRepository;
        this.eventProducer = eventProducer;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.pending-reminder-ms:300000}", initialDelay = 60000)
    public int checkPendingDeliveries() {
        List<Delivery> pendingList = deliveryRepository.findByStatusOrderByCreatedAtAsc("PENDING");
        if (pendingList.isEmpty()) {
            log.debug("Scheduler: no PENDING deliveries found");
            return 0;
        }

        log.info("Scheduler: found {} PENDING deliveries waiting for confirmation/assignment", pendingList.size());
        for (Delivery d : pendingList) {
            eventProducer.sendDeliveryReminderEvent(new DeliveryReminderEvent(
                    UUID.randomUUID().toString(),
                    d.getId(),
                    d.getTrackingCode(),
                    d.getStatus(),
                    "Đơn giao hàng " + d.getTrackingCode() + " đang ở trạng thái PENDING, cần điều phối tài xế",
                    LocalDateTime.now()
            ));
        }
        return pendingList.size();
    }
}
