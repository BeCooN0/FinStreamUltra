package org.example.finstreamultra.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.finstreamultra.dto.TransactionDto;
import org.example.finstreamultra.entity.enums.TransactionStatus;
import org.example.finstreamultra.repository.TransactionRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final TransactionService transactionService;
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final TransactionRepository transactionRepository;

    @KafkaListener(topics = "${finstream.kafka.topic.transaction}", groupId = "bank-group")
    public void handleTransfer(TransactionDto message) {
        try {
            TransactionDto result = transactionService.processTransfer(message.getId());
            sendNotification(result);
        } catch (DataAccessException e) {
            log.error("Technical error during processing transaction: {}", message.getId(), e);
            throw e;
        } catch (Exception e) {
            log.error("Business error during processing transaction: {}", message.getId(), e);
            handleBusinessError(message.getId(), e.getMessage());
        }
    }

    private void handleBusinessError(Long transactionId, String errorMessage) {
        transactionRepository.findById(transactionId).ifPresent(transaction -> {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);

            simpMessagingTemplate.convertAndSend(
                    "/topic/transfers/" + transaction.getSourceAccountNumber(),
                    "Transaction #" + transactionId + " failed: " + errorMessage
            );
        });
    }

    private void sendNotification(TransactionDto result) {
        String statusMessage = result.getStatus() == TransactionStatus.SUCCESS
                ? "successfully completed!"
                : "failed: Insufficient funds or processing error.";

        simpMessagingTemplate.convertAndSend(
                "/topic/transfers/" + result.getSourceAccountNumber(),
                "Transaction #" + result.getId() + " " + statusMessage
        );
    }

}