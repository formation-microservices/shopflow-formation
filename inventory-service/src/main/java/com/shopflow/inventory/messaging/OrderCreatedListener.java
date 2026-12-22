package com.shopflow.inventory.messaging;

import com.shopflow.events.OrderCreatedEvent;
import com.shopflow.events.Topics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/** TP8 : premier consommateur, il se contente d'afficher l'événement reçu. */
@Component
public class OrderCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedListener.class);

    @KafkaListener(topics = Topics.ORDER_CREATED, groupId = "inventory-service")
    public void onOrderCreated(OrderCreatedEvent event,
                               @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                               @Header(KafkaHeaders.OFFSET) long offset) {
        log.info("Reçu OrderCreated commande={} sku={} qté={} (partition={}, offset={})",
                event.orderId(), event.productSku(), event.quantity(), partition, offset);
    }
}
