package com.capco.transaction.client;

import com.capco.transaction.dto.ExternalPaymentRequest;
import com.capco.transaction.dto.ExternalPaymentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Component
public class ExternalPaymentClient {

    private final WebClient webClient;
    private final String apiUrl;

    public ExternalPaymentClient(WebClient.Builder webClientBuilder, @Value("${app.payment.api.url}") String apiUrl) {
        this.webClient = webClientBuilder.build();
        this.apiUrl = apiUrl;
    }

    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public ExternalPaymentResponse submitPayment(ExternalPaymentRequest request) {
        log.info("Sending payment request to external API for transaction: {}", request.transactionId());
        
        return webClient.post()
                .uri(apiUrl)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(ExternalPaymentResponse.class)
                .block();
    }
}
