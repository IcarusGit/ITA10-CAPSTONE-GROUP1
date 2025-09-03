package com.group1.capstone.service;

import com.group1.capstone.model.entity.Cargo;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;


import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CargoConsumer {
    private static final String CARGO_TOPIC = "cargo-events";
    private static final String CARGO_GROUP = "cargo-group";

    @KafkaListener(topics = CARGO_TOPIC, groupId = CARGO_GROUP)
    public void listen(Cargo cargo, @Header("action") String action) {
        log.info("Received CARGO updates: " + action + " " + cargo.getName());
    }
}
