package com.shopflow.order.domain;

import com.shopflow.order.client.CatalogClient;
import com.shopflow.order.client.ProductDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final CatalogClient catalogClient;

    public OrderService(OrderRepository orders, CatalogClient catalogClient) {
        this.orders = orders;
        this.catalogClient = catalogClient;
    }

    @Transactional
    public Order placeOrder(String sku, int quantity, String customer) {
        ProductDto product = fetchProduct(sku);              // appel SYNCHRONE vers catalog-service
        Order order = new Order(product.sku(), product.name(), product.price(), quantity, customer);
        return orders.save(order);
    }

    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    private ProductDto fetchProduct(String sku) {
        try {
            ProductDto product = catalogClient.getProduct(sku);
            if (product == null || !product.active()) {
                throw new ProductUnavailableException(sku);
            }
            return product;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ProductUnavailableException(sku);
        }
    }
}
