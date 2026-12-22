package com.shopflow.inventory.api;

import com.shopflow.inventory.domain.Stock;
import com.shopflow.inventory.domain.StockRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
public class StockController {

    private final StockRepository stocks;

    public StockController(StockRepository stocks) {
        this.stocks = stocks;
    }

    @GetMapping
    public List<StockView> findAll() {
        return stocks.findAll().stream().map(StockView::from).toList();
    }

    public record StockView(String sku, int available) {
        static StockView from(Stock s) {
            return new StockView(s.getSku(), s.getAvailable());
        }
    }
}
