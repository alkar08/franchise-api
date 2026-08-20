package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.BranchRepository;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.domain.repository.ProductRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class UpdateProductStockUseCase {

    private final FranchiseRepository franchiseRepository;
    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;

    public Mono<Product> execute(
            Long franchiseId,
            Long branchId,
            Long productId,
            Integer stock) {

        if (stock == null || stock < 0) {
            return Mono.error(
                    new IllegalArgumentException(
                            "Stock cannot be null or negative"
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
                                        "Branch not found in franchise"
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
                                        "Product not found in branch"
                                )
                        )
                )

                .flatMap(product ->
                        productRepository.updateStock(
                                productId,
                                stock
                        )
                );
    }
}