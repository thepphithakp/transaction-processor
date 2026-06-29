package com.capco.transaction.dto;

import java.time.Instant;

public record ExternalPaymentResponse(
    String status,
    Instant processedAt
) {}
