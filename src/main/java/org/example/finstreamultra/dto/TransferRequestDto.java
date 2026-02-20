package org.example.finstreamultra.dto;

import lombok.Data;
import org.example.finstreamultra.entity.enums.AccountCurrency;
import org.example.finstreamultra.entity.enums.TransactionStatus;
import java.math.BigDecimal;

@Data
public class TransferRequestDto {
    private String  sourceAccountNumber;
    private String  targetAccountNumber;
    private TransactionStatus status;
    private BigDecimal amount;
    private AccountCurrency currency;
    private String referenceId;
}
