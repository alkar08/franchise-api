package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class UpdateFranchiseNameUseCase {

    private final FranchiseRepository franchiseRepository;

    public Mono<Franchise> execute(
            Long franchiseId,
            String name) {

        if (name == null || name.isBlank()) {
            return Mono.error(
                    new IllegalArgumentException(
                            "Name cannot be null or blank"
                    )
            );
        }

        return franchiseRepository.findById(franchiseId)

                .switchIfEmpty(
                        Mono.error(
                                new ResourceNotFoundException(
                                        "Franchise not found"
                                )
                        )
                )

                .flatMap(franchise -> {

                    franchise.setName(name);

                    return franchiseRepository.save(franchise);
                });
    }
}