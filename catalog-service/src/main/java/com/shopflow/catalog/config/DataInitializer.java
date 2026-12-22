package com.shopflow.catalog.config;

import com.shopflow.catalog.domain.Product;
import com.shopflow.catalog.domain.ProductRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/** Jeu de données de démonstration (chargé si la table est vide). */
@Configuration
public class DataInitializer {

    @Bean
    ApplicationRunner seedProducts(ProductRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Product("LAPTOP-PRO-14", "PC portable Pro 14 pouces", new BigDecimal("12990.00")));
                repository.save(new Product("CASQUE-BT", "Casque Bluetooth", new BigDecimal("899.00")));
                repository.save(new Product("CLAVIER-MECA", "Clavier mécanique AZERTY", new BigDecimal("1290.00")));
            }
        };
    }
}
