package com.group1.capstone.service;

import com.group1.capstone.model.entity.User;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;


import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserConsumer {
    private static final String USER_TOPIC = "user-events";
    private static final String USER_GROUP = "user-group";

    @KafkaListener(topics = USER_TOPIC, groupId = USER_GROUP)
    public void listen(User user, @Header("action") String action) {
        log.info("Received USER updates: " + action + " " + user.getFirstName() + " " + user.getLastName());
    }
}
