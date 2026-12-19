package com.example.claims.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "app.kafka.enabled",
        havingValue = "true"
)
public class ClaimNotificationConsumer {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    ClaimNotificationConsumer.class
            );

    @KafkaListener(topics = "claim-status-events")
    public void consume(String message) {

        logger.info(
                "Notification event received: {}",
                message
        );

        // Future implementation:
        // Send email, SMS or in-app notification.
    }
}