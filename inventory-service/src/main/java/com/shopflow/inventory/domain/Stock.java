package com.shopflow.inventory.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "stocks")
public class Stock {

    @Id
    private String sku;

    private int available;

    /** Verrou optimiste : deux réservations simultanées ne peuvent pas "vendre" le même article. */
    @Version
    private long version;

    protected Stock() {
    }

    public Stock(String sku, int available) {
        this.sku = sku;
        this.available = available;
    }

    public boolean canReserve(int quantity) {
        return available >= quantity;
    }

    public void reserve(int quantity) {
        if (!canReserve(quantity)) {
            throw new IllegalStateException("Stock insuffisant pour " + sku);
        }
        available -= quantity;
    }

    public String getSku() { return sku; }
    public int getAvailable() { return available; }
}
