package com.franchise.franchise_api.infrastructure.persistence.repository;

import com.franchise.franchise_api.infrastructure.persistence.entity.ProductEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductR2dbcRepository extends ReactiveCrudRepository<ProductEntity, Long> {
    Flux<ProductEntity> findByBranchId(Long branchId);
    Mono<ProductEntity> findByIdAndBranchId(
            Long productId,
            Long branchId
    );
}
