package com.cosmocats.market.service;

import com.cosmocats.market.domain.Category;
import com.cosmocats.market.domain.Product;
import com.cosmocats.market.exception.ProductNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductService {

    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(0);

    public ProductService() {
        createProduct(new Product(
                null,
                "Galaxy Milk",
                "Cosmic milk for cats",
                new BigDecimal("15.99"),
                new Category(1L, "Food", "Cosmic food")
        ));

        createProduct(new Product(
                null,
                "Star Yarn",
                "Anti-gravity yarn for cosmic cats",
                new BigDecimal("24.99"),
                new Category(2L, "Toys", "Space toys")
        ));
    }

    public List<Product> getAllProducts() {
        return products.values().stream()
                .sorted(Comparator.comparing(Product::getId))
                .toList();
    }

    public Product getProductById(Long id) {
        Product product = products.get(id);
        if (product == null) {
            throw new ProductNotFoundException(id);
        }
        return product;
    }

    public Product createProduct(Product product) {
        long id = nextId.incrementAndGet();
        Product createdProduct = new Product(
                id,
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory()
        );
        products.put(id, createdProduct);
        return createdProduct;
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        Product replacement = new Product(
                id,
                updatedProduct.getName(),
                updatedProduct.getDescription(),
                updatedProduct.getPrice(),
                updatedProduct.getCategory()
        );

        Product updated = products.computeIfPresent(id, (key, existing) -> replacement);
        if (updated == null) {
            throw new ProductNotFoundException(id);
        }
        return updated;
    }

    public List<Product> getProductsPage(int page, int size) {
        List<Product> sortedProducts = getAllProducts();
        long offset = (long) page * size;

        if (offset >= sortedProducts.size()) {
            return List.of();
        }

        int fromIndex = (int) offset;
        int toIndex = Math.min(fromIndex + size, sortedProducts.size());

        return sortedProducts.subList(fromIndex, toIndex);
    }

    public long getTotalProductsCount() {
        return products.size();
    }

    public void deleteProduct(Long id) {
        if (products.remove(id) == null) {
            throw new ProductNotFoundException(id);
        }
    }
}
