package org.example.finstreamultra.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.finstreamultra.entity.enums.TransactionStatus;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
public class TransactionAudit extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String transferReferenceId;
    private Long transactionId;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;
}