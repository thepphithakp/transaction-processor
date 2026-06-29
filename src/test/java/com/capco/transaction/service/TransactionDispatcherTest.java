package com.capco.transaction.service;

import com.capco.transaction.client.ExternalPaymentClient;
import com.capco.transaction.dto.ExternalPaymentRequest;
import com.capco.transaction.dto.ExternalPaymentResponse;
import com.capco.transaction.model.Transaction;
import com.capco.transaction.model.TransactionStatus;
import com.capco.transaction.repository.TransactionRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionDispatcherTest {

    @Mock
    private ExternalPaymentClient paymentClient;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private MeterRegistry meterRegistry;

    @Mock
    private Counter counter;

    @InjectMocks
    private TransactionDispatcher transactionDispatcher;

    private Transaction testTransaction;

    @BeforeEach
    void setUp() {
        testTransaction = Transaction.builder()
                .transactionId("txn-123")
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .payee("test@test.com")
                .status(TransactionStatus.PROCESSING)
                .build();

        lenient().when(meterRegistry.counter(anyString(), anyString(), anyString())).thenReturn(counter);
    }

    @Test
    void testDispatchSuccess() {
        ExternalPaymentResponse mockResponse = new ExternalPaymentResponse("success", Instant.now());
        when(paymentClient.submitPayment(any(ExternalPaymentRequest.class))).thenReturn(mockResponse);

        transactionDispatcher.dispatch(testTransaction);

        assertEquals(TransactionStatus.PROCESSED, testTransaction.getStatus());
        verify(transactionRepository, times(1)).save(testTransaction);
        verify(meterRegistry).counter("transactions.status", "status", "processed");
        verify(counter).increment();
    }

    @Test
    void testDispatchFailure() {
        ExternalPaymentResponse mockResponse = new ExternalPaymentResponse("failed", null);
        when(paymentClient.submitPayment(any(ExternalPaymentRequest.class))).thenReturn(mockResponse);

        transactionDispatcher.dispatch(testTransaction);

        assertEquals(TransactionStatus.FAILED, testTransaction.getStatus());
        verify(transactionRepository, times(1)).save(testTransaction);
        verify(meterRegistry).counter("transactions.status", "status", "failed");
        verify(counter).increment();
    }

    @Test
    void testDispatchException() {
        when(paymentClient.submitPayment(any(ExternalPaymentRequest.class)))
                .thenThrow(new RuntimeException("Connection timeout"));

        transactionDispatcher.dispatch(testTransaction);

        assertEquals(TransactionStatus.FAILED, testTransaction.getStatus());
        verify(transactionRepository, times(1)).save(testTransaction);
        verify(meterRegistry).counter("transactions.status", "status", "failed");
        verify(counter).increment();
    }
}
