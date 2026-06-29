package com.capco.transaction.dto;

import java.math.BigDecimal;

public record ExternalPaymentRequest(
    String transactionId,
    BigDecimal amount,
    String currency,
    String payee
) {}
