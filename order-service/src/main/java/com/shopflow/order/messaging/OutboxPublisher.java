package com.shopflow.order.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.TimeUnit;

/**
 * Relaie les événements de l'outbox vers Kafka toutes les secondes ("polling publisher").
 * En production on utilise souvent Debezium (CDC) qui lit directement le journal de la base.
 *
 * Garantie : AT-LEAST-ONCE. Si l'appli plante après l'envoi mais avant markPublished(),
 * l'événement sera renvoyé -> les consommateurs doivent être idempotents (eventId).
 */
@Component
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxRepository outbox;
    private final KafkaTemplate<String, Object> kafka;
    private final JsonMapper jsonMapper;

    public OutboxPublisher(OutboxRepository outbox, KafkaTemplate<String, Object> kafka, JsonMapper jsonMapper) {
        this.outbox = outbox;
        this.kafka = kafka;
        this.jsonMapper = jsonMapper;
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void publishPending() {
        for (OutboxEvent pending : outbox.findTop50ByPublishedAtIsNullOrderByCreatedAtAsc()) {
            try {
                Object event = jsonMapper.readValue(pending.getPayload(), Class.forName(pending.getEventType()));
                // .get(...) : on attend l'accusé de réception du broker avant de marquer "publié"
                kafka.send(pending.getTopic(), pending.getMessageKey(), event).get(5, TimeUnit.SECONDS);
                pending.markPublished();
                log.info("Outbox -> Kafka : {} (clé {})", pending.getTopic(), pending.getMessageKey());
            } catch (Exception e) {
                log.warn("Kafka indisponible, l'événement {} sera renvoyé au prochain passage", pending.getId());
                return; // on garde l'ordre : on réessaiera au prochain tick
            }
        }
    }
}
