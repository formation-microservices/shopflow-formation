package com.shopflow.catalog;

import com.shopflow.catalog.domain.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test d'INTÉGRATION : contexte Spring complet + vraie base PostgreSQL dans un conteneur jetable.
 * @ServiceConnection injecte automatiquement l'URL / user / mot de passe du conteneur
 * (plus besoin de @DynamicPropertySource).
 * Prérequis : Docker démarré sur le poste.
 */
@Testcontainers
@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "management.tracing.sampling.probability=0"
})
class CatalogIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    ProductRepository repository;

    @Test
    void demoDataIsLoadedInRealPostgres() {
        assertThat(repository.findBySku("LAPTOP-PRO-14")).isPresent();
        assertThat(repository.count()).isGreaterThanOrEqualTo(3);
    }
}
