package com.shopflow.order.config;

import com.shopflow.order.domain.ProductUnavailableException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class ResilienceConfig {

    /**
     * Circuit breaker "catalog" :
     *  - fenêtre glissante des 10 derniers appels
     *  - s'OUVRE si >= 50 % d'échecs (sur au moins 5 appels)
     *  - reste ouvert 10 s, puis passe HALF_OPEN et laisse passer 3 appels de test
     *  - les erreurs MÉTIER (produit inconnu) ne comptent PAS comme des pannes
     *
     * Le timeout est porté par le RestClient (read timeout 3 s, voir HttpClientConfig) :
     * un appel trop lent lève une exception -> compté comme échec.
     */
    @Bean
    Customizer<Resilience4JCircuitBreakerFactory> catalogCircuitBreaker() {
        return factory -> factory.configure(builder -> builder
                .circuitBreakerConfig(CircuitBreakerConfig.custom()
                        .slidingWindowSize(10)
                        .minimumNumberOfCalls(5)
                        .failureRateThreshold(50)
                        .waitDurationInOpenState(Duration.ofSeconds(10))
                        .permittedNumberOfCallsInHalfOpenState(3)
                        .ignoreExceptions(ProductUnavailableException.class)
                        .build()), "catalog");
    }
}
