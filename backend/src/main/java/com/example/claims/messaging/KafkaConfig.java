package com.example.claims.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@ConditionalOnProperty(
        name = "app.kafka.enabled",
        havingValue = "true"
)
public class KafkaConfig {

    @Bean
    public NewTopic claimStatusTopic() {

        return TopicBuilder
                .name("claim-status-events")
                .partitions(1)
                .replicas(1)
                .build();
    }
}