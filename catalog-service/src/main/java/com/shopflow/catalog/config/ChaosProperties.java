package com.shopflow.catalog.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * "Chaos engineering" de formation : permet de simuler un catalog-service lent ou en panne
 * pour observer le circuit breaker côté order-service (TP5).
 *
 * Exemple : lancer catalog-service avec
 *   --shopflow.chaos.delay-ms=4000        (plus lent que le timeout de lecture d'order-service)
 *   --shopflow.chaos.failure-rate=0.5     (50 % de réponses 500)
 */
@ConfigurationProperties(prefix = "shopflow.chaos")
public record ChaosProperties(long delayMs, double failureRate) {
}
