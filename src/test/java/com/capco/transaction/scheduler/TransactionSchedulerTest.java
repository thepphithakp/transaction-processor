package com.capco.transaction.scheduler;

import com.capco.transaction.model.Transaction;
import com.capco.transaction.model.TransactionStatus;
import com.capco.transaction.repository.TransactionRepository;
import com.capco.transaction.service.TransactionDispatcher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionSchedulerTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionDispatcher transactionDispatcher;

    @InjectMocks
    private TransactionScheduler transactionScheduler;

    @Test
    void testProcessPendingTransactions_NoData() {
        when(transactionRepository.findByStatus(TransactionStatus.PENDING))
                .thenReturn(Collections.emptyList());

        transactionScheduler.processPendingTransactions();

        verify(transactionRepository, never()).saveAll(any());
        verify(transactionDispatcher, never()).dispatch(any());
    }

    @Test
    void testProcessPendingTransactions_WithData() {
        Transaction tx1 = new Transaction();
        tx1.setTransactionId("txn-1");
        tx1.setStatus(TransactionStatus.PENDING);
        
        List<Transaction> pendingList = List.of(tx1);

        when(transactionRepository.findByStatus(TransactionStatus.PENDING))
                .thenReturn(pendingList);

        transactionScheduler.processPendingTransactions();

        assertEquals(TransactionStatus.PROCESSING, tx1.getStatus());

        verify(transactionRepository, times(1)).saveAll(pendingList);

        verify(transactionDispatcher, times(1)).dispatch(tx1);
    }
}
