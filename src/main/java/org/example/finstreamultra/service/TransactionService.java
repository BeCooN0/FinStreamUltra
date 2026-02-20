package org.example.finstreamultra.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.finstreamultra.dto.TransactionDto;
import org.example.finstreamultra.dto.TransferRequestDto;
import org.example.finstreamultra.entity.Account;
import org.example.finstreamultra.entity.OutboxEvent;
import org.example.finstreamultra.entity.Transaction;
import org.example.finstreamultra.entity.TransactionAudit;
import org.example.finstreamultra.entity.enums.TransactionStatus;
import org.example.finstreamultra.mapper.TransactionMapper;
import org.example.finstreamultra.repository.AccountRepository;
import org.example.finstreamultra.repository.OutboxRepository;
import org.example.finstreamultra.repository.TransactionAuditRepository;
import org.example.finstreamultra.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final TransactionAuditRepository transactionAuditRepository;
    private final OutboxRepository outboxRepository;
    private final TransactionMapper transactionMapper;
    private final ObjectMapper objectMapper;

    @Transactional
    public TransactionDto initiateTransfer(TransferRequestDto dto) {
        Account sourceAccount = accountRepository.findAccountNumber(dto.getSourceAccountNumber())
                .orElseThrow(() -> new RuntimeException("Source account not found"));

        if (sourceAccount.getBalance().compareTo(dto.getAmount()) < 0) {
            throw new RuntimeException("Insufficient funds");
        }

        Optional<Transaction> existingTransaction = transactionRepository.findByReferenceId(dto.getReferenceId());
        if (existingTransaction.isPresent()) {
            return transactionMapper.toDto(existingTransaction.get());
        }

        Transaction transaction = transactionMapper.toEntity(dto);
        transaction.setStatus(TransactionStatus.CREATED);
        transaction.setCreatedAt(Instant.now());

        Transaction saved = transactionRepository.save(transaction);
        logAudit(saved, TransactionStatus.CREATED);

        TransactionDto transactionDto = transactionMapper.toDto(saved);
        saveOutboxEvent(transactionDto);

        return transactionDto;
    }

    @Transactional
    public TransactionDto processTransfer(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        if (transaction.getStatus() == TransactionStatus.SUCCESS || transaction.getStatus() == TransactionStatus.FAILED) {
            return transactionMapper.toDto(transaction);
        }


        logAudit(transaction, TransactionStatus.PROCESSED_IN_KAFKA);

        try {
            Account sourceAccount = accountRepository.findAccountNumberWithLock(transaction.getSourceAccountNumber())
                    .orElseThrow(() -> new RuntimeException("Source account not found"));

            Account targetAccount = accountRepository.findAccountNumberWithLock(transaction.getTargetAccountNumber())
                    .orElseThrow(() -> new RuntimeException("Target account not found"));

            if (sourceAccount.getBalance().compareTo(transaction.getAmount()) < 0) {
                transaction.setStatus(TransactionStatus.FAILED);
                logAudit(transaction, TransactionStatus.FAILED);
            } else {
                sourceAccount.setBalance(sourceAccount.getBalance().subtract(transaction.getAmount()));
                targetAccount.setBalance(targetAccount.getBalance().add(transaction.getAmount()));

                accountRepository.save(sourceAccount);
                accountRepository.save(targetAccount);

                transaction.setStatus(TransactionStatus.SUCCESS);
                logAudit(transaction, TransactionStatus.SUCCESS);
            }
        } catch (Exception e) {
            transaction.setStatus(TransactionStatus.FAILED);
            logAudit(transaction, TransactionStatus.FAILED);
        }

        Transaction finalTransaction = transactionRepository.save(transaction);
        return transactionMapper.toDto(finalTransaction);
    }

    private void logAudit(Transaction transaction, TransactionStatus status) {
        TransactionAudit audit = new TransactionAudit();
        audit.setTransactionId(transaction.getId());
        audit.setTransferReferenceId(transaction.getReferenceId());
        audit.setStatus(status);
        audit.setCreatedAt(Instant.now());

        transactionAuditRepository.save(audit);
    }

        private void saveOutboxEvent(TransactionDto dto) {
        try {
            OutboxEvent event = new OutboxEvent();
            event.setAggregateId(dto.getId().toString());
            event.setEventType("TRANSACTION_CREATED");
            event.setPayload(objectMapper.writeValueAsString(dto));
            event.setCreatedAt(Instant.now());
            event.setProcessed(false);

            outboxRepository.save(event);
        } catch (Exception e) {
            throw new RuntimeException("Error serializing outbox event", e);
        }
    }
}