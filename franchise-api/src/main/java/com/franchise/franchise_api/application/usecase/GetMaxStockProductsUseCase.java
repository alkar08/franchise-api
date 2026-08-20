package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.application.dto.MaxStockProductResponse;

import com.franchise.franchise_api.domain.repository.BranchRepository;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.domain.repository.ProductRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class GetMaxStockProductsUseCase {

    private final FranchiseRepository franchiseRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;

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
                        branchRepository.findByFranchiseId(franchiseId)
                )
                .flatMap(branch ->
                        productRepository
                                .findByBranchId(branch.getId())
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
                                )
                );
    }
}