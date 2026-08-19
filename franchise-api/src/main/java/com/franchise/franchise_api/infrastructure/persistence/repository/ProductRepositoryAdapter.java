package com.franchise.franchise_api.infrastructure.persistence.repository;

import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.ProductRepository;
import com.franchise.franchise_api.infrastructure.persistence.entity.ProductEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepository {

    private final ProductJpaRepository productJpaRepository;

    @Override
    public Optional<Product> findById(Long id) {

        return productJpaRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public Product save(Product product) {

        ProductEntity entity = toEntity(product);

        ProductEntity savedEntity =
                productJpaRepository.save(entity);

        return toDomain(savedEntity);
    }

    @Override
    public Product updateStock(Long productId, Integer stock) {

        ProductEntity productEntity = productJpaRepository.findById(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found"));

        productEntity.setStock(stock);

        ProductEntity savedEntity =
                productJpaRepository.save(productEntity);

        return toDomain(savedEntity);
    }

    // =========================================================
    // ENTITY -> DOMAIN
    // =========================================================

    private Product toDomain(ProductEntity entity) {

        Product product = new Product();

        product.setId(entity.getId());
        product.setName(entity.getName());
        product.setStock(entity.getStock());

        return product;
    }

    // =========================================================
    // DOMAIN -> ENTITY
    // =========================================================

    private ProductEntity toEntity(Product product) {

        ProductEntity entity = new ProductEntity();

        entity.setId(product.getId());
        entity.setName(product.getName());
        entity.setStock(product.getStock());

        return entity;
    }
}