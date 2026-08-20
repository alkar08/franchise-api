package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.BranchRepository;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.domain.repository.ProductRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class UpdateProductNameUseCase {

    private final FranchiseRepository franchiseRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;

    public Mono<Product> execute(
            Long franchiseId,
            Long branchId,
            Long productId,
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

                .flatMap(franchise ->
                        branchRepository.findByIdAndFranchiseId(
                                branchId,
                                franchiseId
                        )
                )

                .switchIfEmpty(
                        Mono.error(
                                new ResourceNotFoundException(
                                        "Branch not found"
                                )
                        )
                )

                .flatMap(branch ->
                        productRepository.findByIdAndBranchId(
                                productId,
                                branchId
                        )
                )

                .switchIfEmpty(
                        Mono.error(
                                new ResourceNotFoundException(
                                        "Product not found"
                                )
                        )

                )

                .flatMap(product -> {

                    product.setName(name);

                    return productRepository.save(
                            branchId,
                            product
                    );
                });
    }
}