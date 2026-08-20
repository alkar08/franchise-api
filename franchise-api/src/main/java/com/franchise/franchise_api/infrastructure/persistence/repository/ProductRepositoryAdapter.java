package com.franchise.franchise_api.infrastructure.persistence.repository;

import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.ProductRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import com.franchise.franchise_api.infrastructure.persistence.entity.ProductEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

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
    public Mono<Product> save(Long branchId, Product product) {

        ProductEntity entity = toEntity(branchId, product);

        return productR2dbcRepository.save(entity)
                .map(this::toDomain);
    }

    @Override
    public Mono<Product> updateStock(Long productId, Integer stock) {

        return productR2dbcRepository.findById(productId)
                .switchIfEmpty(
                        Mono.error(
                                new ResourceNotFoundException(
                                        "Product not found"
                                )
                        )
                )
                .flatMap(entity -> {
                    entity.setStock(stock);
                    return productR2dbcRepository.save(entity);
                })
                .map(this::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long productId) {
        return productR2dbcRepository.deleteById(productId);
    }

    @Override
    public Mono<Product> findByIdAndBranchId(
            Long productId,
            Long branchId) {

        return productR2dbcRepository
                .findByIdAndBranchId(productId, branchId)
                .map(this::toDomain);
    }
    @Override
    public Flux<Product> findByBranchId(Long branchId) {

        return productR2dbcRepository
                .findByBranchId(branchId)
                .map(this::toDomain);
    }

    private Product toDomain(ProductEntity entity) {
        Product product = new Product();
        product.setId(entity.getId());
        product.setName(entity.getName());
        product.setStock(entity.getStock());
        return product;
    }

    private ProductEntity toEntity(Long branchId, Product product) {
        ProductEntity entity = new ProductEntity();
        entity.setId(product.getId());
        entity.setName(product.getName());
        entity.setStock(product.getStock());
        entity.setBranchId(branchId);
        return entity;
    }
}