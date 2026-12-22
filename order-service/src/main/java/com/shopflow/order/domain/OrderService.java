package com.shopflow.order.domain;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class OrderService {

    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    public Order placeOrder(String sku, int quantity, String customer) {
        // TP2 : prix et libellé fixes. Au TP3, on les demandera au catalogue.
        Order order = new Order(sku, "Produit " + sku, new BigDecimal("100.00"), quantity, customer);
        return orders.save(order);
    }

    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }
}
