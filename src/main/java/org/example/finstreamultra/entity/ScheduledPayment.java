package org.example.finstreamultra.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import org.example.finstreamultra.entity.enums.FREQUENTLY;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Data
public class ScheduledPayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String sourceAccountId;
    private String targetAccountId;
    private BigDecimal amount;
    private Instant executionTime;
    private FREQUENTLY frequently;
    private boolean isActive;
}
