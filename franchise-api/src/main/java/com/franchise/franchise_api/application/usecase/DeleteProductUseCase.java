package com.franchise.franchise_api.application.usecase;


import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.domain.repository.ProductRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class DeleteProductUseCase {

    private final FranchiseRepository franchiseRepository;
    private final ProductRepository productRepository;

    public Mono<Void> execute(
            Long franchiseId,
            Long branchId,
            Long productId) {

        return franchiseRepository.findById(franchiseId)

                .switchIfEmpty(
                        Mono.error(
                                new ResourceNotFoundException(
                                        "Franchise not found"
                                )
                        )
                )

                .flatMap(franchise -> {

                    boolean branchExists = franchise.getBranches()
                            .stream()
                            .anyMatch(branch ->
                                    branch.getId().equals(branchId));

                    if (!branchExists) {
                        return Mono.error(
                                new ResourceNotFoundException(
                                        "Branch not found"
                                )
                        );
                    }

                    return productRepository
                            .findByIdAndBranchId(productId, branchId);
                })

                .switchIfEmpty(
                        Mono.error(
                                new IllegalArgumentException(
                                        "Product not found"
                                )
                        )
                )

                .then(Mono.defer(() ->
                        productRepository.deleteById(productId)
                ));
    }
}