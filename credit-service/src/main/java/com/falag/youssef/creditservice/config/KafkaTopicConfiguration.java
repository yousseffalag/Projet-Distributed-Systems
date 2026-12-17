package com.falag.youssef.creditservice.config;

import com.falag.youssef.creditevents.CreditTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfiguration {
    @Bean
    NewTopic creditCreatedTopic() {
        return TopicBuilder.name(CreditTopics.CREATED).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic creditDecidedTopic() {
        return TopicBuilder.name(CreditTopics.DECIDED).partitions(1).replicas(1).build();
    }
}
