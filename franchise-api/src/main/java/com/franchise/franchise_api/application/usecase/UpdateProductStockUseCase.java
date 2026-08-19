package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.domain.repository.ProductRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class UpdateProductStockUseCase {

    private final FranchiseRepository franchiseRepository;
    private final ProductRepository productRepository;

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

                .map(franchise ->
                        findBranch(franchise, branchId)
                )

                .flatMap(branch -> {

                    boolean productBelongsToBranch =
                            branch.getProducts()
                                    .stream()
                                    .anyMatch(product ->
                                            product.getId().equals(productId)
                                    );

                    if (!productBelongsToBranch) {
                        return Mono.error(
                                new ResourceNotFoundException(
                                        "Product not found in branch"
                                )
                        );
                    }

                    return productRepository.updateStock(
                            productId,
                            stock
                    );
                });
    }

    private Branch findBranch(
            Franchise franchise,
            Long branchId) {

        return franchise.getBranches()
                .stream()
                .filter(branch ->
                        branch.getId().equals(branchId)
                )
                .findFirst()
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Branch not found in franchise"
                        )
                );
    }
}
