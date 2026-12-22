package com.shopflow.order.domain;

import com.shopflow.order.client.CatalogGateway;
import com.shopflow.order.client.ProductDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final CatalogGateway catalog;

    public OrderService(OrderRepository orders, CatalogGateway catalog) {
        this.orders = orders;
        this.catalog = catalog;
    }

    @Transactional
    public Order placeOrder(String sku, int quantity, String customer) {
        ProductDto product = catalog.findActiveProduct(sku);   // appel synchrone PROTÉGÉ (circuit breaker)
        Order order = new Order(product.sku(), product.name(), product.price(), quantity, customer);
        return orders.save(order);
    }

    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }
}
