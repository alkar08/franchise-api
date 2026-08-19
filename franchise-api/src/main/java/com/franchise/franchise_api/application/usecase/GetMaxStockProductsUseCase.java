package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.application.dto.MaxStockProductResponse;
import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Comparator;

@RequiredArgsConstructor
public class GetMaxStockProductsUseCase {

    private final FranchiseRepository franchiseRepository;
    public Flux<MaxStockProductResponse> execute(Long franchiseId) {

        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(
                        Mono.error(
                                new ResourceNotFoundException(
                                        "Franchise not found"
                                )
                        )
                )
                .flatMapMany(franchise ->
                        Flux.fromIterable(franchise.getBranches())
                )
                .filter(branch ->
                        !branch.getProducts().isEmpty()
                )
                .flatMap(this::getMaxStockProduct);
    }

    private Mono<MaxStockProductResponse> getMaxStockProduct(
            Branch branch) {

        return Flux.fromIterable(branch.getProducts())
                .reduce((product1, product2) ->
                        product1.getStock() >= product2.getStock()
                                ? product1
                                : product2
                )
                .map(product ->
                        new MaxStockProductResponse(
                                branch.getId(),
                                branch.getName(),
                                product.getId(),
                                product.getName(),
                                product.getStock()
                        )
                );
    }
}
