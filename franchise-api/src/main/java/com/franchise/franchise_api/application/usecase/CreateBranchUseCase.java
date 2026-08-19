package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class CreateBranchUseCase {

    private final FranchiseRepository franchiseRepository;

    public Mono<Franchise> execute(
            Long franchiseId,
            String name) {

        return franchiseRepository.findById(franchiseId)

                .switchIfEmpty(
                        Mono.error(
                                new ResourceNotFoundException(
                                        "Franchise not found")))

                .flatMap(franchise -> {

                    Branch branch = new Branch();
                    branch.setName(name);

                    franchise.addBranch(branch);

                    return franchiseRepository.save(franchise);
                });
    }
}
