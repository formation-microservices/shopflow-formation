package com.shopflow.order.domain;

import com.shopflow.events.OrderCreatedEvent;
import com.shopflow.events.Topics;
import com.shopflow.order.client.CatalogGateway;
import com.shopflow.order.client.ProductDto;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final CatalogGateway catalog;
    private final KafkaTemplate<String, Object> kafka;

    public OrderService(OrderRepository orders, CatalogGateway catalog, KafkaTemplate<String, Object> kafka) {
        this.orders = orders;
        this.catalog = catalog;
        this.kafka = kafka;
    }

    @Transactional
    public Order placeOrder(String sku, int quantity, String customer) {
        ProductDto product = catalog.findActiveProduct(sku);
        Order order = orders.save(new Order(product.sku(), product.name(), product.price(), quantity, customer));

        // TP8 : envoi DIRECT à Kafka après la sauvegarde.
        // Attention : c'est un « dual write » (base + Kafka sans transaction commune). Corrigé au TP10 (outbox).
        kafka.send(Topics.ORDER_CREATED, String.valueOf(order.getId()),
                new OrderCreatedEvent(UUID.randomUUID(), order.getId(), order.getProductSku(), order.getQuantity(),
                        order.getTotalAmount(), order.getCustomer(), Instant.now()));
        return order;
    }

    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }
}
