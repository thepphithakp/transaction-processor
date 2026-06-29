package com.capco.transaction.controller;

import com.capco.transaction.dto.ExternalPaymentRequest;
import com.capco.transaction.dto.ExternalPaymentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@Slf4j
@RestController
@RequestMapping("/mock/payments")
public class MockPaymentController {

    @PostMapping("/submit")
    public ResponseEntity<ExternalPaymentResponse> submitPayment(@RequestBody ExternalPaymentRequest request) {
        log.info("Mock API received payment submission for transaction: {}", request.transactionId());
        try {
            Thread.sleep((long) (Math.random() * 500) + 100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        ExternalPaymentResponse response = new ExternalPaymentResponse("success", Instant.now());
        log.info("Mock API responding with success for transaction: {}", request.transactionId());
        
        return ResponseEntity.ok(response);
    }
}
