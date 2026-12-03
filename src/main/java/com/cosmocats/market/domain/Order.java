package com.cosmocats.market.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Order {

    private Long id;
    private List<Product> products = new ArrayList<>();
    private OrderStatus status;

    public Order() {
    }

    public Order(Long id, List<Product> products, OrderStatus status) {
        this.id = id;
        setProducts(products);
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<Product> getProducts() {
        return Collections.unmodifiableList(products);
    }

    public void setProducts(List<Product> products) {
        this.products = new ArrayList<>();
        if (products != null) {
            products.stream()
                    .filter(Objects::nonNull)
                    .forEach(this.products::add);
        }
    }

    public void addProduct(Product product) {
        if (product != null) {
            this.products.add(product);
        }
    }

    public void removeProduct(Product product) {
        this.products.remove(product);
    }

    public BigDecimal getTotalPrice() {
        return products.stream()
                .filter(Objects::nonNull)
                .map(Product::getPrice)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
