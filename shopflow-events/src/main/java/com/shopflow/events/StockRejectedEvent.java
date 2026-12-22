package com.shopflow.events;

import java.time.Instant;
import java.util.UUID;

/** Fait : "le stock n'a pas pu être réservé" -> déclenche la compensation côté commande. */
public record StockRejectedEvent(UUID eventId, Long orderId, String productSku, String reason, Instant occurredAt) {
}
