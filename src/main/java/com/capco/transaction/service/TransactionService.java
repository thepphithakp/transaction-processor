package com.capco.transaction.service;

import com.capco.transaction.dto.TransactionRequest;
import com.capco.transaction.model.Transaction;
import com.capco.transaction.model.TransactionStatus;
import com.capco.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.micrometer.core.instrument.MeterRegistry;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final MeterRegistry meterRegistry;

    @Transactional
    public void submitTransaction(TransactionRequest request) {
        log.info("Received transaction submission for ID: {}", request.transactionId());
        
        Transaction transaction = Transaction.builder()
                .transactionId(request.transactionId())
                .amount(request.amount())
                .currency(request.currency())
                .payee(request.payee())
                .timestamp(request.timestamp())
                .status(TransactionStatus.PENDING)
                .build();
                
        transactionRepository.save(transaction);
        meterRegistry.counter("transactions.status", "status", "pending").increment();
        log.info("Transaction {} saved as PENDING", request.transactionId());
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }
}
