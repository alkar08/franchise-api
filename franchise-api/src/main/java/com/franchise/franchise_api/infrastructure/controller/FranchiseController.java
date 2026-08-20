package com.franchise.franchise_api.infrastructure.controller;

import com.franchise.franchise_api.application.dto.MaxStockProductResponse;
import com.franchise.franchise_api.application.usecase.CreateFranchiseUseCase;
import com.franchise.franchise_api.application.usecase.GetMaxStockProductsUseCase;
import com.franchise.franchise_api.application.usecase.UpdateFranchiseNameUseCase;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.infrastructure.controller.dto.CreateFranchiseRequest;
import com.franchise.franchise_api.infrastructure.controller.dto.UpdateNameRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("api/franchises")
@RequiredArgsConstructor
public class FranchiseController {

    private final CreateFranchiseUseCase createFranchiseUseCase;
    private final GetMaxStockProductsUseCase getMaxStockProductsUseCase;
    private final UpdateFranchiseNameUseCase updateFranchiseNameUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Franchise> create(
            @RequestBody CreateFranchiseRequest request) {

        return createFranchiseUseCase
                .execute(request.name());
    }

    @GetMapping("/{franchiseId}/products/max-stock")
    public Flux<MaxStockProductResponse> getMaxStockProducts(
            @PathVariable Long franchiseId) {

        return getMaxStockProductsUseCase.execute(franchiseId);
    }

    @PatchMapping("/{franchiseId}")
    public Mono<Franchise> updateFranchiseName(
            @PathVariable Long franchiseId,
            @RequestBody UpdateNameRequest request) {

        return updateFranchiseNameUseCase.execute(
                franchiseId,
                request.name()
        );
    }

}
