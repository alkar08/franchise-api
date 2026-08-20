package com.franchise.franchise_api.infrastructure.persistence.repository;

import com.franchise.franchise_api.infrastructure.persistence.entity.BranchEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BranchR2dbcRepository extends ReactiveCrudRepository<BranchEntity, Long> {
    Flux<BranchEntity> findByFranchiseId(Long franchiseId);
    Mono<BranchEntity> findByIdAndFranchiseId(
            Long id,
            Long franchiseId);
}
