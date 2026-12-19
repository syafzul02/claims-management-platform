package com.example.claims.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import tools.jackson.databind.json.JsonMapper;

@Component
@ConditionalOnProperty(
        name = "app.kafka.enabled",
        havingValue = "true"
)
public class ClaimEventProducer {

    private static final Logger logger =
            LoggerFactory.getLogger(ClaimEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;

    private final JsonMapper jsonMapper;

    public ClaimEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper jsonMapper
    ) {

        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }

    // Publish only after the database transaction commits.
    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void publish(ClaimStatusEvent event) {

        try {

            String payload =
                    jsonMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    "claim-status-events",
                    event.claimId().toString(),
                    payload
            ).whenComplete((result, exception) -> {

                if (exception != null) {

                    logger.error(
                            "Failed to publish event {}",
                            event.eventId(),
                            exception
                    );

                } else {

                    logger.info(
                            "Published claim event: {}",
                            payload
                    );
                }
            });

        } catch (Exception exception) {

            logger.error(
                    "Unable to publish claim event {}",
                    event.eventId(),
                    exception
            );
        }
    }
}