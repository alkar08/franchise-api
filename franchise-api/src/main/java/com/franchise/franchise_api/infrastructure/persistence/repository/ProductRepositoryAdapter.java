package com.franchise.franchise_api.infrastructure.persistence.repository;

import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.ProductRepository;
import com.franchise.franchise_api.infrastructure.persistence.entity.ProductEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepository {

    private final ProductR2dbcRepository productR2dbcRepository;

    @Override
    public Mono<Product> findById(Long id) {

        return productR2dbcRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public Mono<Product> save(Product product) {

        ProductEntity entity = toEntity(product);

        return productR2dbcRepository.save(entity)
                .map(this::toDomain);
    }

    @Override
    public Mono<Product> updateStock(Long productId, Integer stock) {

        return productR2dbcRepository.findById(productId)
                .switchIfEmpty(
                        Mono.error(
                                new IllegalArgumentException("Product not found")
                        )
                )
                .flatMap(entity -> {

                    entity.setStock(stock);

                    return productR2dbcRepository.save(entity);
                })
                .map(this::toDomain);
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