package org.example.finstreamultra.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.finstreamultra.entity.enums.AccountCurrency;
import org.example.finstreamultra.entity.enums.AccountStatus;
import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
public class Account extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private String accountNumber;
    private AccountStatus status;
    private BigDecimal balance;
    private AccountCurrency currency;
}
