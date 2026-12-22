package com.shopflow.order.messaging;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * TRANSACTIONAL OUTBOX : l'événement est écrit dans une table de la base du service,
 * dans la MÊME transaction que la commande. Un publieur asynchrone l'envoie ensuite à Kafka.
 * => soit la commande ET l'événement existent, soit aucun des deux. Fini le "dual write".
 */
@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String topic;

    /** Clé Kafka (ici l'id de commande) : garantit l'ordre des événements d'une même commande. */
    @Column(nullable = false)
    private String messageKey;

    /** Nom complet de la classe de l'événement (pour le re-désérialiser au moment de l'envoi). */
    @Column(nullable = false)
    private String eventType;

    @Column(nullable = false, columnDefinition = "text")
    private String payload;

    private Instant createdAt;

    private Instant publishedAt;

    protected OutboxEvent() {
    }

    public OutboxEvent(UUID id, String topic, String messageKey, String eventType, String payload) {
        this.id = id;
        this.topic = topic;
        this.messageKey = messageKey;
        this.eventType = eventType;
        this.payload = payload;
        this.createdAt = Instant.now();
    }

    public void markPublished() {
        this.publishedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getTopic() { return topic; }
    public String getMessageKey() { return messageKey; }
    public String getEventType() { return eventType; }
    public String getPayload() { return payload; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getPublishedAt() { return publishedAt; }
}
