package com.shopflow.order.api;

import com.shopflow.order.domain.Order;
import com.shopflow.order.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(Long id, String productSku, String productName, int quantity,
                            BigDecimal unitPrice, BigDecimal totalAmount, OrderStatus status,
                            String customer, Instant createdAt) {

    public static OrderResponse from(Order o) {
        return new OrderResponse(o.getId(), o.getProductSku(), o.getProductName(), o.getQuantity(),
                o.getUnitPrice(), o.getTotalAmount(), o.getStatus(), o.getCustomer(), o.getCreatedAt());
    }
}
