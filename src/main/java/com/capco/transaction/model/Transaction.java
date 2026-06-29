package com.capco.transaction.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transactions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    
    @Id
    private String transactionId;
    
    private BigDecimal amount;
    private String currency;
    private String payee;
    
    private Instant timestamp;
    
    @Enumerated(EnumType.STRING)
    private TransactionStatus status;
    
    private Instant processedAt;
}
