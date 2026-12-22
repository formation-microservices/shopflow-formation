package com.shopflow.inventory.domain;

import com.shopflow.events.OrderCreatedEvent;
import com.shopflow.events.StockRejectedEvent;
import com.shopflow.events.StockReservedEvent;
import com.shopflow.events.Topics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    /** TP9 : une quantité de 99 simule une erreur TECHNIQUE (message "empoisonné") -> retries puis DLT. */
    static final int POISON_QUANTITY = 99;

    private final StockRepository stocks;
    private final ProcessedEventRepository processedEvents;
    private final KafkaTemplate<String, Object> kafka;

    public InventoryService(StockRepository stocks, ProcessedEventRepository processedEvents,
                            KafkaTemplate<String, Object> kafka) {
        this.stocks = stocks;
        this.processedEvents = processedEvents;
        this.kafka = kafka;
    }

    @Transactional
    public void handle(OrderCreatedEvent event) {
        // 1) IDEMPOTENCE : déjà traité ? on ignore (le doublon est "absorbé")
        if (processedEvents.existsById(event.eventId())) {
            log.info("Événement {} déjà traité -> ignoré (doublon)", event.eventId());
            return;
        }
        if (event.quantity() == POISON_QUANTITY) {
            throw new IllegalStateException("Erreur technique simulée pour la commande " + event.orderId());
        }

        // 2) LOGIQUE MÉTIER : réserver ou refuser
        String key = String.valueOf(event.orderId());
        Stock stock = stocks.findById(event.productSku()).orElse(null);
        if (stock != null && stock.canReserve(event.quantity())) {
            stock.reserve(event.quantity());
            kafka.send(Topics.STOCK_RESERVED, key, new StockReservedEvent(
                    UUID.randomUUID(), event.orderId(), event.productSku(), event.quantity(), Instant.now()));
            log.info("Stock réservé : commande {} ({} x {})", event.orderId(), event.quantity(), event.productSku());
        } else {
            String reason = stock == null ? "Article non géré en stock" : "Stock insuffisant (" + stock.getAvailable() + " dispo)";
            kafka.send(Topics.STOCK_REJECTED, key, new StockRejectedEvent(
                    UUID.randomUUID(), event.orderId(), event.productSku(), reason, Instant.now()));
            log.info("Stock refusé : commande {} -> {}", event.orderId(), reason);
        }

        // 3) Mémoriser l'eventId dans la MÊME transaction que la mise à jour du stock
        processedEvents.save(new ProcessedEvent(event.eventId()));

        // NB : l'envoi Kafka ci-dessus n'est pas dans la transaction BD (dual write).
        // Pour une garantie totale, on appliquerait ici aussi le pattern Outbox (voir order-service).
    }
}
