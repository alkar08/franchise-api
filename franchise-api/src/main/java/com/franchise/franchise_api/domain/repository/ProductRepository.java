package com.franchise.franchise_api.domain.repository;
import com.franchise.franchise_api.domain.model.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


public interface ProductRepository {

    Mono<Product> findById(Long id);
    Mono<Product> save(Long branchId, Product product);
    Mono<Product> updateStock(Long productId, Integer stock);
    Mono<Void> deleteById(Long productId);
    Mono<Product> findByIdAndBranchId(Long productId, Long branchId);
    Flux<Product> findByBranchId(Long branchId);
}
