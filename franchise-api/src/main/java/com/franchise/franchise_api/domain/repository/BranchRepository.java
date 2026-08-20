package com.franchise.franchise_api.domain.repository;

import com.franchise.franchise_api.domain.model.Branch;
import reactor.core.publisher.Mono;

public interface BranchRepository {
    Mono<Branch> save(Long franchiseId, Branch branch);
    Mono<Branch> findByIdAndFranchiseId(
            Long branchId,
            Long franchiseId
    );
}
