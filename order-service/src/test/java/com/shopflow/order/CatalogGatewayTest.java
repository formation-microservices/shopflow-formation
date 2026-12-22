package com.shopflow.order;

import com.shopflow.order.client.CatalogClient;
import com.shopflow.order.client.CatalogGateway;
import com.shopflow.order.client.CatalogUnavailableException;
import com.shopflow.order.client.ProductDto;
import com.shopflow.order.domain.ProductUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/** Test UNITAIRE de la logique d'appel + fallback (sans Spring, sans réseau). */
class CatalogGatewayTest {

    /** Circuit breaker "transparent" : exécute l'appel et bascule sur le fallback en cas d'erreur. */
    static final CircuitBreaker PASS_THROUGH = new CircuitBreaker() {
        @Override
        public <T> T run(Supplier<T> toRun, Function<Throwable, T> fallback) {
            try {
                return toRun.get();
            } catch (Throwable t) {
                return fallback.apply(t);
            }
        }
    };

    CatalogClient client = mock(CatalogClient.class);
    CatalogGateway gateway = newGateway();

    @SuppressWarnings({"rawtypes", "unchecked"})
    private CatalogGateway newGateway() {
        CircuitBreakerFactory factory = mock(CircuitBreakerFactory.class);
        given(factory.create("catalog")).willReturn(PASS_THROUGH);
        return new CatalogGateway(client, factory);
    }

    @Test
    void returnsProductWhenCatalogAnswers() {
        given(client.getProduct("CASQUE-BT"))
                .willReturn(new ProductDto("CASQUE-BT", "Casque", new BigDecimal("899"), true));

        assertThat(gateway.findActiveProduct("CASQUE-BT").price()).isEqualByComparingTo("899");
    }

    @Test
    void inactiveProductIsABusinessError() {
        given(client.getProduct("OLD")).willReturn(new ProductDto("OLD", "Ancien", BigDecimal.ONE, false));

        assertThatThrownBy(() -> gateway.findActiveProduct("OLD"))
                .isInstanceOf(ProductUnavailableException.class);
    }

    @Test
    void technicalFailureBecomesCatalogUnavailable() {
        given(client.getProduct(anyString())).willThrow(new ResourceAccessException("Read timed out"));

        assertThatThrownBy(() -> gateway.findActiveProduct("CASQUE-BT"))
                .isInstanceOf(CatalogUnavailableException.class);
    }
}
