package com.shopflow.events;

/** Noms des topics Kafka : un topic = un type de FAIT métier, nommé au passé. */
public final class Topics {

    public static final String ORDER_CREATED = "shopflow.order.created";
    public static final String STOCK_RESERVED = "shopflow.stock.reserved";
    public static final String STOCK_REJECTED = "shopflow.stock.rejected";

    private Topics() {
    }
}
