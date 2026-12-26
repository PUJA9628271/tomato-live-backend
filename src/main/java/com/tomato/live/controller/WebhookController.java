package com.tomato.live.controller;

import com.tomato.live.domain.Payment;
import com.tomato.live.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    private final PaymentService paymentService;

    public WebhookController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public record PaymentWebhookRequest(
            @NotBlank String eventId,
            @NotNull UUID orderId,
            @NotNull @DecimalMin("0.00") BigDecimal amount,
            @NotNull Payment.Status status
    ) {}

    @PostMapping("/payments")
    public ResponseEntity<Payment> handlePaymentWebhook(@Valid @RequestBody PaymentWebhookRequest request) {
        Payment payment = paymentService.processWebhookEvent(
                request.eventId(),
                request.orderId(),
                request.amount(),
                request.status()
        );
        return ResponseEntity.ok(payment);
    }
}
