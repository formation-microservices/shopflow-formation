package com.shopflow.notification;

import com.shopflow.events.OrderCreatedEvent;
import com.shopflow.events.StockRejectedEvent;
import com.shopflow.events.StockReservedEvent;
import com.shopflow.events.Topics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@SpringBootApplication
public class NotificationApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationApplication.class, args);
    }

    /**
     * Même topic que inventory-service, mais AUTRE consumer group (notification-service)
     * -> chaque groupe reçoit TOUS les messages (fan-out / publish-subscribe).
     * Ajouter ce service n'a demandé AUCUNE modification d'order-service : c'est le découplage.
     */
    @Component
    static class NotificationListener {

        private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

        @KafkaListener(topics = Topics.ORDER_CREATED)
        void onOrderCreated(OrderCreatedEvent e) {
            log.info("📧 [{}] Nous avons bien reçu votre commande n°{} ({} MAD)", e.customer(), e.orderId(), e.totalAmount());
        }

        @KafkaListener(topics = Topics.STOCK_RESERVED)
        void onStockReserved(StockReservedEvent e) {
            log.info("📧 Commande n°{} confirmée, préparation en cours", e.orderId());
        }

        @KafkaListener(topics = Topics.STOCK_REJECTED)
        void onStockRejected(StockRejectedEvent e) {
            log.info("📧 Désolé, commande n°{} annulée : {}", e.orderId(), e.reason());
        }
    }
}
