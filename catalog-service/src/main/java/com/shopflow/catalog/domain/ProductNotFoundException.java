package com.shopflow.catalog.domain;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String sku) {
        super("Produit introuvable : " + sku);
    }
}
