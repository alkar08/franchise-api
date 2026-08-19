package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;

@AllArgsConstructor
public class CreateProductUseCase {
    private final FranchiseRepository franchiseRepository;

    public Mono<Franchise> execute(
            Long franchiseId,
            Long branchId,
            String name,
            Integer stock) {

        return franchiseRepository.findById(franchiseId)

                .switchIfEmpty(
                        Mono.error(
                                new ResourceNotFoundException("Franchise not found")
                        )
                )

                .map(franchise -> {

                    Branch branch = franchise.getBranches()
                            .stream()
                            .filter(b -> b.getId().equals(branchId))
                            .findFirst()
                            .orElseThrow(
                                    () -> new ResourceNotFoundException(
                                            "Branch not found"
                                    )
                            );

                    Product product = new Product();
                    product.setName(name);
                    product.setStock(stock);

                    branch.addProduct(product);

                    return franchise;
                })

                .flatMap(franchiseRepository::save);
    }
}
