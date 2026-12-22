package com.shopflow.order.messaging;

import com.shopflow.events.StockRejectedEvent;
import com.shopflow.events.StockReservedEvent;
import com.shopflow.events.Topics;
import com.shopflow.order.domain.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fin de la SAGA (chorégraphie) : order-service réagit à la réponse d'inventory-service.
 *  - StockReserved -> CONFIRMED
 *  - StockRejected -> REJECTED  (action de COMPENSATION : on annule la commande)
 * Idempotent par construction : confirm()/reject() ne font rien si la commande n'est plus PENDING.
 */
@Component
public class StockEventsListener {

    private static final Logger log = LoggerFactory.getLogger(StockEventsListener.class);
    private final OrderRepository orders;

    public StockEventsListener(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    @KafkaListener(topics = Topics.STOCK_RESERVED, groupId = "order-service")
    public void onStockReserved(StockReservedEvent event) {
        orders.findById(event.orderId()).ifPresent(order -> {
            order.confirm();
            log.info("Commande {} -> {}", order.getId(), order.getStatus());
        });
    }

    @Transactional
    @KafkaListener(topics = Topics.STOCK_REJECTED, groupId = "order-service")
    public void onStockRejected(StockRejectedEvent event) {
        orders.findById(event.orderId()).ifPresent(order -> {
            order.reject();
            log.info("Commande {} -> {} ({})", order.getId(), order.getStatus(), event.reason());
        });
    }
}
