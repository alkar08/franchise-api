package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.repository.BranchRepository;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class CreateBranchUseCase {

    private final FranchiseRepository franchiseRepository;
    private final BranchRepository branchRepository;

    public Mono<Branch> execute(
            Long franchiseId,
            String name) {

        return franchiseRepository.findById(franchiseId)

                .switchIfEmpty(
                        Mono.error(
                                new ResourceNotFoundException(
                                        "Franchise not found"
                                )
                        )
                )

                .flatMap(franchise -> {

                    Branch branch = new Branch();
                    branch.setName(name);

                    return branchRepository.save(
                            franchiseId,
                            branch
                    );
                });
    }
}