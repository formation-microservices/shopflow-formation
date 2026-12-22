package com.shopflow.order.domain;

/** Le produit demandé n'existe pas ou n'est pas actif dans le catalogue. */
public class ProductUnavailableException extends RuntimeException {

    public ProductUnavailableException(String sku) {
        super("Produit indisponible : " + sku);
    }
}
