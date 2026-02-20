package org.example.finstreamultra.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.finstreamultra.entity.OutboxEvent;
import org.example.finstreamultra.repository.OutboxRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisherService {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${finstream.kafka.topic.transaction}")
    private String topicName;

    @Scheduled(fixedDelay = 500)
    @Transactional
    public void publishOutboxEvents() {
        List<OutboxEvent> events = outboxRepository.findByProcessedFalse();

        for (OutboxEvent event : events) {
            try {
                kafkaTemplate.send(topicName, event.getAggregateId(), event.getPayload());
                event.setProcessed(true);
                outboxRepository.save(event);
                log.info("Event published to Kafka: ID={}, AggregateID={}", event.getId(), event.getAggregateId());
            } catch (Exception e) {
                log.error("Failed to publish event: ID={}", event.getId(), e);
            }
        }
    }
}