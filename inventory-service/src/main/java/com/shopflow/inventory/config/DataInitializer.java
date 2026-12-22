package com.shopflow.inventory.config;

import com.shopflow.inventory.domain.Stock;
import com.shopflow.inventory.domain.StockRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    ApplicationRunner seedStocks(StockRepository stocks) {
        return args -> {
            if (stocks.count() == 0) {
                stocks.save(new Stock("LAPTOP-PRO-14", 5));
                stocks.save(new Stock("CASQUE-BT", 50));
                stocks.save(new Stock("CLAVIER-MECA", 0));   // rupture -> commande REJECTED
            }
        };
    }
}
