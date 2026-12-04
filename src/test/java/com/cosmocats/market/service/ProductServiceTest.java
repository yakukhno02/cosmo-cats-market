package com.cosmocats.market.service;

import com.cosmocats.market.domain.Category;
import com.cosmocats.market.domain.Product;
import com.cosmocats.market.exception.ProductNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("ProductService Unit Tests")
class ProductServiceTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService();
    }

    @Nested
    @DisplayName("getAllProducts()")
    class GetAllProducts {

        @Test
        @DisplayName("should return initial seed products")
        void shouldReturnAllInitialProducts() {
            List<Product> products = productService.getAllProducts();

            assertThat(products).hasSize(2);
            assertThat(products).extracting(Product::getName)
                    .containsExactly("Galaxy Milk", "Star Yarn");
        }

        @Test
        @DisplayName("should include newly created product in returned list")
        void shouldIncludeCreatedProduct() {
            Product created = productService.createProduct(new Product(
                    null,
                    "Nebula Collar",
                    "Glowing collar",
                    new BigDecimal("14.50"),
                    new Category(3L, "Accessories", "Space gear")
            ));

            List<Product> products = productService.getAllProducts();

            assertThat(products).contains(created);
        }
    }

    @Nested
    @DisplayName("getProductById(Long id)")
    class GetProductById {

        @Test
        @DisplayName("should return product when found by existing ID")
        void shouldReturnProductWhenIdExists() {
            Product created = productService.createProduct(new Product(
                    null,
                    "Comet Treats",
                    "Crunchy treats",
                    new BigDecimal("11.25"),
                    new Category(3L, "Food", "Cosmic food")
            ));

            Product found = productService.getProductById(created.getId());

            assertThat(found).isNotNull();
            assertThat(found.getId()).isEqualTo(created.getId());
            assertThat(found.getName()).isEqualTo("Comet Treats");
            assertThat(found.getPrice()).isEqualByComparingTo(new BigDecimal("11.25"));
            assertThat(found.getCategory().getName()).isEqualTo("Food");
        }

        @Test
        @DisplayName("should throw ProductNotFoundException when ID does not exist")
        void shouldThrowExceptionWhenIdDoesNotExist() {
            assertThatThrownBy(() -> productService.getProductById(999L))
                    .isInstanceOf(ProductNotFoundException.class)
                    .hasMessage("Product with id 999 was not found");
        }
    }

    @Nested
    @DisplayName("createProduct(Product product)")
    class CreateProduct {

        @Test
        @DisplayName("should assign generated ID and store new product")
        void shouldAssignIdAndStoreProduct() {
            long initialCount = productService.getTotalProductsCount();
            Product newProduct = new Product(
                    null,
                    "Comet Laser",
                    "Cosmic laser pointer",
                    new BigDecimal("30.00"),
                    new Category(3L, "Gadgets", "Cosmic gadgets")
            );

            Product created = productService.createProduct(newProduct);

            assertThat(created.getId()).isNotNull().isPositive();
            assertThat(productService.getTotalProductsCount()).isEqualTo(initialCount + 1);
            assertThat(productService.getProductById(created.getId())).isEqualTo(created);
        }

        @Test
        @DisplayName("should increment ID for each new product")
        void shouldIncrementIdSequentially() {
            Product p1 = productService.createProduct(new Product(null, "Item 1", "Desc", BigDecimal.ONE, null));
            Product p2 = productService.createProduct(new Product(null, "Item 2", "Desc", BigDecimal.TEN, null));

            assertThat(p2.getId()).isEqualTo(p1.getId() + 1);
        }
    }

    @Nested
    @DisplayName("updateProduct(Long id, Product updatedProduct)")
    class UpdateProduct {

        @Test
        @DisplayName("should update all fields of existing product")
        void shouldUpdateExistingProduct() {
            Product existing = productService.createProduct(new Product(
                    null,
                    "Original Comet Toy",
                    "Old description",
                    new BigDecimal("10.00"),
                    new Category(3L, "Toys", "Space toys")
            ));

            Category newCategory = new Category(4L, "Accessories", "Cosmic items");
            Product updatedInfo = new Product(
                    null,
                    "Super Galaxy Toy",
                    "New description",
                    new BigDecimal("19.99"),
                    newCategory
            );

            Product result = productService.updateProduct(existing.getId(), updatedInfo);

            assertThat(result.getId()).isEqualTo(existing.getId());
            assertThat(result.getName()).isEqualTo("Super Galaxy Toy");
            assertThat(result.getDescription()).isEqualTo("New description");
            assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("19.99"));
            assertThat(result.getCategory()).isEqualTo(newCategory);

            Product inService = productService.getProductById(existing.getId());
            assertThat(inService.getName()).isEqualTo("Super Galaxy Toy");
        }

        @Test
        @DisplayName("should throw ProductNotFoundException when updating non-existent product")
        void shouldThrowExceptionWhenUpdatingNonExistentProduct() {
            Product updatedInfo = new Product(
                    null,
                    "Non-existent",
                    "Desc",
                    BigDecimal.TEN,
                    null
            );

            assertThatThrownBy(() -> productService.updateProduct(888L, updatedInfo))
                    .isInstanceOf(ProductNotFoundException.class)
                    .hasMessage("Product with id 888 was not found");
        }
    }

    @Nested
    @DisplayName("getProductsPage(int page, int size)")
    class GetProductsPage {

        @Test
        @DisplayName("should return first page with requested size")
        void shouldReturnFirstPage() {
            productService.createProduct(new Product(null, "Page Item 1", "Desc", BigDecimal.ONE, null));
            productService.createProduct(new Product(null, "Page Item 2", "Desc", BigDecimal.TEN, null));
            List<Product> allProducts = productService.getAllProducts();

            List<Product> page = productService.getProductsPage(0, 1);

            assertThat(page).containsExactly(allProducts.getFirst());
        }

        @Test
        @DisplayName("should return second page with correct item")
        void shouldReturnSecondPage() {
            productService.createProduct(new Product(null, "Page Item 1", "Desc", BigDecimal.ONE, null));
            productService.createProduct(new Product(null, "Page Item 2", "Desc", BigDecimal.TEN, null));
            List<Product> allProducts = productService.getAllProducts();

            List<Product> page = productService.getProductsPage(1, 1);

            assertThat(page).containsExactly(allProducts.get(1));
        }

        @Test
        @DisplayName("should return empty list when offset exceeds products count")
        void shouldReturnEmptyListWhenOffsetExceedsSize() {
            int total = (int) productService.getTotalProductsCount();

            List<Product> page = productService.getProductsPage(total + 5, 10);

            assertThat(page).isEmpty();
        }

        @Test
        @DisplayName("should return partial page when size exceeds remaining elements")
        void shouldReturnPartialPageWhenSizeExceedsRemaining() {
            productService.createProduct(new Product(null, "Extra Item", "Desc", BigDecimal.ONE, null));
            int total = (int) productService.getTotalProductsCount();

            List<Product> page = productService.getProductsPage(0, total + 10);

            assertThat(page).hasSize(total);
        }
    }

    @Nested
    @DisplayName("getTotalProductsCount()")
    class GetTotalProductsCount {

        @Test
        @DisplayName("should return accurate count of stored products")
        void shouldReturnCorrectTotalCount() {
            long initialCount = productService.getTotalProductsCount();

            productService.createProduct(new Product(null, "Comet Paws", "Desc", BigDecimal.ONE, null));
            assertThat(productService.getTotalProductsCount()).isEqualTo(initialCount + 1);
        }
    }

    @Nested
    @DisplayName("deleteProduct(Long id)")
    class DeleteProduct {

        @Test
        @DisplayName("should remove existing product from store")
        void shouldDeleteExistingProduct() {
            Product created = productService.createProduct(new Product(
                    null,
                    "Disposable Toy",
                    "Desc",
                    BigDecimal.ONE,
                    null
            ));
            long countBeforeDelete = productService.getTotalProductsCount();

            productService.deleteProduct(created.getId());

            assertThat(productService.getTotalProductsCount()).isEqualTo(countBeforeDelete - 1);
            assertThatThrownBy(() -> productService.getProductById(created.getId()))
                    .isInstanceOf(ProductNotFoundException.class);
        }

        @Test
        @DisplayName("should throw ProductNotFoundException when deleting non-existent product")
        void shouldThrowExceptionWhenDeletingNonExistentProduct() {
            assertThatThrownBy(() -> productService.deleteProduct(777L))
                    .isInstanceOf(ProductNotFoundException.class)
                    .hasMessage("Product with id 777 was not found");
        }
    }
}
