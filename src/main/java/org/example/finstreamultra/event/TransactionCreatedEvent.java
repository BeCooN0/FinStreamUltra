package org.example.finstreamultra.event;

import lombok.Data;

import lombok.RequiredArgsConstructor;
import org.example.finstreamultra.dto.TransactionDto;

@Data
@RequiredArgsConstructor
public class TransactionCreatedEvent {
    private final TransactionDto transactionDto;
}