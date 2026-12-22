package com.shopflow.events;

import java.time.Instant;
import java.util.UUID;

/** Fait : "le stock a été réservé pour la commande". */
public record StockReservedEvent(UUID eventId, Long orderId, String productSku, int quantity, Instant occurredAt) {
}
