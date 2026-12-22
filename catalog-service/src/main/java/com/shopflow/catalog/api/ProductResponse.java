package com.shopflow.catalog.api;

import com.shopflow.catalog.domain.Product;

import java.math.BigDecimal;

public record ProductResponse(String sku, String name, BigDecimal price, boolean active) {

    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getSku(), p.getName(), p.getPrice(), p.isActive());
    }
}
