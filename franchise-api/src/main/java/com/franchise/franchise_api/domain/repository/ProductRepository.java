package com.franchise.franchise_api.domain.repository;
import com.franchise.franchise_api.domain.model.Product;
import reactor.core.publisher.Mono;

import java.util.Optional;

public interface ProductRepository {

    Mono<Product> findById(Long id);
    Mono<Product> save(Product product);
    Mono<Product> updateStock(Long productId, Integer stock);
}
