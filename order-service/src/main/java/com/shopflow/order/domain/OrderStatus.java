package com.shopflow.order.domain;

public enum OrderStatus {
    /** Commande enregistrée, en attente de la réservation de stock. */
    PENDING,
    /** Stock réservé : commande validée. */
    CONFIRMED,
    /** Stock insuffisant : commande refusée (compensation de la saga). */
    REJECTED
}
