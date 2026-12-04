package com.cosmocats.market.repository;

import com.cosmocats.market.repository.entity.ProductEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    @Override
    @EntityGraph(attributePaths = "category")
    Page<ProductEntity> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "category")
    Optional<ProductEntity> findById(Long id);

    Optional<ProductEntity> findByNameAndCategoryId(String name, Long categoryId);

    List<ProductEntity> findByCategoryId(Long categoryId);
}
