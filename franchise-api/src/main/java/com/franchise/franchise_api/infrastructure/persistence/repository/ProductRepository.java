package com.franchise.franchise_api.infrastructure.persistence.repository;

import com.franchise.franchise_api.infrastructure.persistence.entity.ProductEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface ProductRepository extends ReactiveCrudRepository<ProductEntity, Long> {
}
