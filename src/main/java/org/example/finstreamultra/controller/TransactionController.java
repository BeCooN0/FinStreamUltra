package org.example.finstreamultra.controller;

import lombok.RequiredArgsConstructor;
import org.example.finstreamultra.dto.TransactionDto;
import org.example.finstreamultra.dto.TransferRequestDto;
import org.example.finstreamultra.service.RateLimiterService;
import org.example.finstreamultra.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transaction")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final RateLimiterService rateLimiterService;

    @PostMapping("/transfer")
    public ResponseEntity<TransactionDto> addTransaction(@RequestBody TransferRequestDto dto) {
        try {
            rateLimiterService.checkLimit(dto.getSourceAccountNumber());
        } catch (Exception e) {
            return ResponseEntity.status(429).build();
        }
        if (dto.getAmount().signum() <= 0) {
            return ResponseEntity.badRequest().build();
        }

        TransactionDto pendingTransaction = transactionService.initiateTransfer(dto);

        return ResponseEntity.accepted().body(pendingTransaction);
    }
}