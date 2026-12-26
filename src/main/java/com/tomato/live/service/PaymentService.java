package com.tomato.live.service;

import com.tomato.live.domain.Order;
import com.tomato.live.domain.Payment;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Payment processWebhookEvent(String eventId, UUID orderId, BigDecimal amount, Payment.Status status) {
        return paymentRepository.findByEventId(eventId).orElseGet(() -> {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

            Payment payment = new Payment();
            payment.setEventId(eventId);
            payment.setOrderId(orderId);
            payment.setAmount(amount);
            payment.setStatus(status);
            Payment saved = paymentRepository.save(payment);

            if (status == Payment.Status.SUCCEEDED && order.getStatus() == Order.Status.CREATED) {
                order.setStatus(Order.Status.CONFIRMED);
                orderRepository.save(order);
            }
            return saved;
        });
    }
}
