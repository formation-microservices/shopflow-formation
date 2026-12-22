package com.shopflow.order.client;

import java.math.BigDecimal;

/**
 * Vue LOCALE du produit côté order-service.
 * On ne partage pas de classe avec catalog-service : chaque service garde son propre modèle
 * (tolerant reader : les champs inconnus sont ignorés).
 */
public record ProductDto(String sku, String name, BigDecimal price, boolean active) {
}
