package com.franchise.franchise_api.infrastructure.persistence.repository;
import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.repository.BranchRepository;
import com.franchise.franchise_api.infrastructure.persistence.entity.BranchEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class BranchRepositoryAdapter implements BranchRepository {

    private final BranchR2dbcRepository branchR2dbcRepository;
    @Override
    public Mono<Branch> save(Long franchiseId, Branch branch) {

        BranchEntity entity = new BranchEntity();

        entity.setId(branch.getId());
        entity.setName(branch.getName());
        entity.setFranchiseId(franchiseId);

        return branchR2dbcRepository
                .save(entity)
                .map(this::toDomain);
    }
    @Override
    public Mono<Branch> findByIdAndFranchiseId(
            Long branchId,
            Long franchiseId) {

        return branchR2dbcRepository
                .findByIdAndFranchiseId(branchId, franchiseId)
                .map(this::toDomain);
    }
    @Override
    public Flux<Branch> findByFranchiseId(Long franchiseId) {

        return branchR2dbcRepository
                .findByFranchiseId(franchiseId)
                .map(this::toDomain);
    }

    private Branch toDomain(BranchEntity entity) {
        Branch branch = new Branch();
        branch.setId(entity.getId());
        branch.setName(entity.getName());
        branch.setFranchiseId(entity.getFranchiseId());
        return branch;
    }
}