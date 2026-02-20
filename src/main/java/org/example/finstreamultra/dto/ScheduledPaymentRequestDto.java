package org.example.finstreamultra.dto;

import lombok.Data;
import org.example.finstreamultra.entity.enums.FREQUENTLY;
import java.math.BigDecimal;
import java.time.Instant;

@Data
public class ScheduledPaymentRequestDto {
    private Instant executionDate;
    private BigDecimal amount;
    private String sourceAccountId;
    private FREQUENTLY frequently;
    private String targetAccountId;
}
