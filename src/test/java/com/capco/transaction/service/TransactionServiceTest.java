package com.capco.transaction.service;

import com.capco.transaction.dto.TransactionRequest;
import com.capco.transaction.model.Transaction;
import com.capco.transaction.model.TransactionStatus;
import com.capco.transaction.repository.TransactionRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private MeterRegistry meterRegistry;

    @Mock
    private Counter counter;

    @InjectMocks
    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        lenient().when(meterRegistry.counter(anyString(), anyString(), anyString())).thenReturn(counter);
    }

    @Test
    void testSubmitTransaction() {
        TransactionRequest request = new TransactionRequest(
                "txn-001",
                new BigDecimal("500.00"),
                "USD",
                "test@test.com",
                Instant.now()
        );

        transactionService.submitTransaction(request);

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository, times(1)).save(captor.capture());

        Transaction savedTx = captor.getValue();
        assertEquals("txn-001", savedTx.getTransactionId());
        assertEquals(new BigDecimal("500.00"), savedTx.getAmount());
        assertEquals(TransactionStatus.PENDING, savedTx.getStatus());
        
        verify(meterRegistry).counter("transactions.status", "status", "pending");
        verify(counter).increment();
    }

    @Test
    void testGetAllTransactions() {
        Transaction tx = new Transaction();
        tx.setTransactionId("txn-001");
        
        when(transactionRepository.findAll()).thenReturn(List.of(tx));

        List<Transaction> result = transactionService.getAllTransactions();
        assertEquals(1, result.size());
        assertEquals("txn-001", result.get(0).getTransactionId());
    }
}
