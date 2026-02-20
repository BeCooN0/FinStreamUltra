package org.example.finstreamultra.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.finstreamultra.entity.enums.AccountCurrency;
import org.example.finstreamultra.entity.enums.TransactionStatus;
import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
public class Transaction extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String sourceAccountNumber;
    private String targetAccountNumber;
    private TransactionStatus status;
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    private AccountCurrency currency;
    private String referenceId;
}
