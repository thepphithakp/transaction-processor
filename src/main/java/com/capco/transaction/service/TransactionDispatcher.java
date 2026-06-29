package com.capco.transaction.service;

import com.capco.transaction.client.ExternalPaymentClient;
import com.capco.transaction.dto.ExternalPaymentRequest;
import com.capco.transaction.dto.ExternalPaymentResponse;
import com.capco.transaction.model.Transaction;
import com.capco.transaction.model.TransactionStatus;
import com.capco.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.micrometer.core.instrument.MeterRegistry;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionDispatcher {

    private final ExternalPaymentClient paymentClient;
    private final TransactionRepository transactionRepository;
    private final MeterRegistry meterRegistry;

    @Async("transactionExecutor")
    @Transactional
    public void dispatch(Transaction transaction) {
        log.info("Dispatching transaction: {}", transaction.getTransactionId());
        
        try {
            ExternalPaymentRequest request = new ExternalPaymentRequest(
                    transaction.getTransactionId(),
                    transaction.getAmount(),
                    transaction.getCurrency(),
                    transaction.getPayee()
            );

            ExternalPaymentResponse response = paymentClient.submitPayment(request);

            if ("success".equalsIgnoreCase(response.status())) {
                transaction.setStatus(TransactionStatus.PROCESSED);
                transaction.setProcessedAt(response.processedAt() != null ? response.processedAt() : Instant.now());
                transactionRepository.save(transaction);
                meterRegistry.counter("transactions.status", "status", "processed").increment();
                log.info("Successfully processed transaction: {}", transaction.getTransactionId());
            } else {
                markAsFailed(transaction, "External API returned non-success status: " + response.status());
            }
        } catch (Exception e) {
            markAsFailed(transaction, "Error during dispatch: " + e.getMessage());
        }
    }

    private void markAsFailed(Transaction transaction, String reason) {
        log.error("Failed to process transaction {}: {}", transaction.getTransactionId(), reason);
        transaction.setStatus(TransactionStatus.FAILED);
        transactionRepository.save(transaction);
        meterRegistry.counter("transactions.status", "status", "failed").increment();
    }
}
