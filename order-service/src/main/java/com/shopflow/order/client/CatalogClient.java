package com.shopflow.order.client;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

/**
 * Client HTTP DÉCLARATIF (Spring Framework 6.1+) : on décrit l'API distante,
 * Spring génère l'implémentation (équivalent natif d'OpenFeign).
 */
@HttpExchange("/api/products")
public interface CatalogClient {

    @GetExchange("/{sku}")
    ProductDto getProduct(@PathVariable String sku);
}
