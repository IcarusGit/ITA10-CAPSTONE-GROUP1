package com.group1.capstone.service;

import com.group1.capstone.model.entity.TrackingEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;


import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TrackingEventConsumer {
    private static final String TE_TOPIC = "tracking-e-events";
    private static final String TE_GROUP = "tracking-e-group";

     @KafkaListener(topics = TE_TOPIC, groupId = TE_GROUP)
    public void listen(
            TrackingEvent trackingEvent,
            @Header("action") String action,
            @Header("status") String status,
            @Header("cargo") String cargo) {
        log.info("Received TRACKING EVENT updates: " + action + " " + cargo + " with status "
                + status);
    }
}
