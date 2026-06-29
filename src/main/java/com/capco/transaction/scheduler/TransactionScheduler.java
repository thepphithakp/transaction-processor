package com.capco.transaction.scheduler;

import com.capco.transaction.model.Transaction;
import com.capco.transaction.model.TransactionStatus;
import com.capco.transaction.repository.TransactionRepository;
import com.capco.transaction.service.TransactionDispatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionScheduler {

    private final TransactionRepository transactionRepository;
    private final TransactionDispatcher transactionDispatcher;

    @Scheduled(cron = "${app.scheduler.cron}")
    public void processPendingTransactions() {
        log.info("Starting scheduled job to process PENDING transactions...");
        
        List<Transaction> pendingTransactions = transactionRepository.findByStatus(TransactionStatus.PENDING);
        
        if (pendingTransactions.isEmpty()) {
            log.info("No pending transactions found.");
            return;
        }

        log.info("Found {} pending transactions. Submitting to dispatcher...", pendingTransactions.size());

        for (Transaction transaction : pendingTransactions) {
            transaction.setStatus(TransactionStatus.PROCESSING);
        }
        transactionRepository.saveAll(pendingTransactions);

        for (Transaction transaction : pendingTransactions) {
            transactionDispatcher.dispatch(transaction);
        }
        
        log.info("Finished submitting transactions to dispatcher.");
    }
}
