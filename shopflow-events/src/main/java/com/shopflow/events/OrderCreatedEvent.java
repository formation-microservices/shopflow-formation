package com.shopflow.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Fait : "une commande a été créée".
 * eventId : identifiant UNIQUE de l'événement -> permet au consommateur d'être idempotent.
 * Clé Kafka utilisée à l'envoi : orderId -> tous les événements d'une commande vont
 * dans la même partition (ordre garanti pour cette commande).
 */
public record OrderCreatedEvent(
        UUID eventId,
        Long orderId,
        String productSku,
        int quantity,
        BigDecimal totalAmount,
        String customer,
        Instant occurredAt) {
}
