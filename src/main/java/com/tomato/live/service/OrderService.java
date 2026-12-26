package com.tomato.live.service;

import com.tomato.live.domain.Order;
import com.tomato.live.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Order createOrder(String customerId, BigDecimal totalAmount, String idempotencyKey) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            return orderRepository.findByIdempotencyKey(idempotencyKey)
                    .orElseGet(() -> saveNewOrder(customerId, totalAmount, idempotencyKey));
        }
        return saveNewOrder(customerId, totalAmount, null);
    }

    private Order saveNewOrder(String customerId, BigDecimal totalAmount, String idempotencyKey) {
        Order order = new Order();
        order.setCustomerId(customerId);
        order.setTotalAmount(totalAmount);
        order.setIdempotencyKey(idempotencyKey);
        order.setStatus(Order.Status.CREATED);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order getOrder(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
    }
}v
