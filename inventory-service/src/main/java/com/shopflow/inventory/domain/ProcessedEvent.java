package com.shopflow.inventory.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Table de DÉDOUBLONNAGE : Kafka garantit "at-least-once", un message peut donc arriver 2 fois
 * (rebalance, retry, crash avant commit d'offset). On mémorise les eventId déjà traités
 * dans la MÊME transaction que la modification métier -> consommateur idempotent.
 */
@Entity
@Table(name = "processed_events")
public class ProcessedEvent {

    @Id
    private UUID eventId;

    private Instant processedAt;

    protected ProcessedEvent() {
    }

    public ProcessedEvent(UUID eventId) {
        this.eventId = eventId;
        this.processedAt = Instant.now();
    }

    public UUID getEventId() { return eventId; }
    public Instant getProcessedAt() { return processedAt; }
}
