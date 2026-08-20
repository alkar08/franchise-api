package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.BranchRepository;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.domain.repository.ProductRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class CreateProductUseCase {

    private final FranchiseRepository franchiseRepository;
    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;

    public Mono<Product> execute(
            Long franchiseId,
            Long branchId,
            String name,
            Integer stock) {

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

                .flatMap(branch -> {

                    Product product = new Product();
                    product.setName(name);
                    product.setStock(stock);

                    return productRepository.save(
                            branchId,
                            product
                    );
                });
    }
}
