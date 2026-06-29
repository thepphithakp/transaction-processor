package com.capco.transaction;

import com.capco.transaction.dto.TransactionRequest;
import com.capco.transaction.model.Transaction;
import com.capco.transaction.model.TransactionStatus;
import com.capco.transaction.repository.TransactionRepository;
import com.capco.transaction.scheduler.TransactionScheduler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@AutoConfigureMockMvc
class TransactionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionScheduler transactionScheduler;

    @Test
    void testTransactionProcessingFlow() throws Exception {
        String txId = "txn-test-001";
        TransactionRequest request = new TransactionRequest(
                txId,
                new BigDecimal("1234.56"),
                "USD",
                "cat@example.com",
                Instant.now()
        );

        mockMvc.perform(MockMvcRequestBuilders.post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted());

        Optional<Transaction> savedTxOpt = transactionRepository.findById(txId);
        assertTrue(savedTxOpt.isPresent());
        assertEquals(TransactionStatus.PENDING, savedTxOpt.get().getStatus());

        transactionScheduler.processPendingTransactions();

        Thread.sleep(1000);

        Transaction processedTx = transactionRepository.findById(txId).orElseThrow();
        assertEquals(TransactionStatus.PROCESSED, processedTx.getStatus());
        assertNotNull(processedTx.getProcessedAt());
    }
}
