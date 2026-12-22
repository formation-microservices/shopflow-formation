package com.shopflow.order.client;

import com.shopflow.order.domain.ProductUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

/**
 * Encapsule l'appel distant + la résilience. Le reste du code métier
 * ne voit qu'une méthode Java : findActiveProduct(sku).
 */
@Component
public class CatalogGateway {

    private static final Logger log = LoggerFactory.getLogger(CatalogGateway.class);

    private final CatalogClient catalogClient;
    private final CircuitBreaker circuitBreaker;

    public CatalogGateway(CatalogClient catalogClient, CircuitBreakerFactory<?, ?> circuitBreakerFactory) {
        this.catalogClient = catalogClient;
        this.circuitBreaker = circuitBreakerFactory.create("catalog");
    }

    public ProductDto findActiveProduct(String sku) {
        return circuitBreaker.run(() -> callCatalog(sku), this::fallback);
    }

    private ProductDto callCatalog(String sku) {
        try {
            ProductDto product = catalogClient.getProduct(sku);
            if (product == null || !product.active()) {
                throw new ProductUnavailableException(sku);
            }
            return product;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ProductUnavailableException(sku);
        }
    }

    /**
     * Fallback : on distingue l'erreur MÉTIER (produit inconnu -> on la relance telle quelle)
     * de la panne TECHNIQUE (timeout, 5xx, circuit ouvert -> 503).
     */
    private ProductDto fallback(Throwable error) {
        if (error instanceof ProductUnavailableException business) {
            throw business;
        }
        log.warn("catalog-service indisponible ({}), fallback déclenché", error.toString());
        throw new CatalogUnavailableException(error);
    }
}
