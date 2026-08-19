package com.franchise.franchise_api.infrastructure.persistence.repository;

import com.franchise.franchise_api.infrastructure.persistence.entity.FranchiseEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface FranchiseR2dbcRepository extends ReactiveCrudRepository<FranchiseEntity, Long> {
}
