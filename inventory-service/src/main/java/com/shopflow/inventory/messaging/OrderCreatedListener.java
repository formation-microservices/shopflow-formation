package com.shopflow.inventory.messaging;

import com.shopflow.events.OrderCreatedEvent;
import com.shopflow.events.Topics;
import com.shopflow.inventory.domain.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class OrderCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedListener.class);

    private final InventoryService inventoryService;

    public OrderCreatedListener(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /**
     * Retries NON BLOQUANTS : en cas d'erreur, le message part dans un topic de retry
     * (shopflow.order.created-retry-1000, -retry-2000...) et la partition principale continue d'avancer.
     * Après 3 tentatives -> topic DLT (shopflow.order.created-dlt).
     */
    @RetryableTopic(attempts = "3", backOff = @BackOff(delay = 1000, multiplier = 2.0))
    @KafkaListener(topics = Topics.ORDER_CREATED, groupId = "inventory-service")
    public void onOrderCreated(OrderCreatedEvent event,
                               @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                               @Header(KafkaHeaders.OFFSET) long offset) {
        log.info("Reçu OrderCreated commande={} (partition={}, offset={})", event.orderId(), partition, offset);
        inventoryService.handle(event);
    }

    /** Dead Letter Topic : le message n'a pas pu être traité -> alerte + analyse manuelle. */
    @DltHandler
    public void onDeadLetter(OrderCreatedEvent event,
                             @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("☠ Message en DLT ({}) : commande {} non traitée -> intervention nécessaire", topic, event.orderId());
    }
}
