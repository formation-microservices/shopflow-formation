package com.shopflow.order.domain;

import com.shopflow.events.OrderCreatedEvent;
import com.shopflow.events.Topics;
import com.shopflow.order.client.CatalogGateway;
import com.shopflow.order.client.ProductDto;
import com.shopflow.order.messaging.OutboxWriter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final CatalogGateway catalog;
    private final OutboxWriter outbox;

    public OrderService(OrderRepository orders, CatalogGateway catalog, OutboxWriter outbox) {
        this.orders = orders;
        this.catalog = catalog;
        this.outbox = outbox;
    }

    /**
     * 1) appel SYNCHRONE au catalogue (prix, libellé) - protégé par circuit breaker
     * 2) commande enregistrée en PENDING
     * 3) événement OrderCreated écrit dans l'OUTBOX, même transaction
     * La suite (stock, confirmation) est ASYNCHRONE : la réponse HTTP part tout de suite avec PENDING.
     */
    @Transactional
    public Order placeOrder(String sku, int quantity, String customer) {
        ProductDto product = catalog.findActiveProduct(sku);
        Order order = orders.save(new Order(product.sku(), product.name(), product.price(), quantity, customer));

        UUID eventId = UUID.randomUUID();
        outbox.write(Topics.ORDER_CREATED, String.valueOf(order.getId()), eventId,
                new OrderCreatedEvent(eventId, order.getId(), order.getProductSku(), order.getQuantity(),
                        order.getTotalAmount(), order.getCustomer(), Instant.now()));
        return order;
    }

    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }
}
