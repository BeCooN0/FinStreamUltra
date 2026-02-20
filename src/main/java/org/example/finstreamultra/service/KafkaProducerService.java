package org.example.finstreamultra.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.finstreamultra.dto.TransactionDto;
import org.example.finstreamultra.event.TransactionCreatedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${finstream.kafka.topic.transaction}")
    private String topicName;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleTransactionCreated(TransactionCreatedEvent event) {
        TransactionDto dto = event.getTransactionDto();
        log.info("Sending transaction to Kafka: {}", dto.getId());
        kafkaTemplate.send(topicName, dto.getSourceAccountNumber(), dto);
    }
}