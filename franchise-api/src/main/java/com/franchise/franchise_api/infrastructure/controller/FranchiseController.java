package com.franchise.franchise_api.infrastructure.controller;

import com.franchise.franchise_api.application.dto.MaxStockProductResponse;
import com.franchise.franchise_api.application.usecase.CreateFranchiseUseCase;
import com.franchise.franchise_api.application.usecase.GetMaxStockProductsUseCase;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.infrastructure.controller.dto.CreateFranchiseRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/franchises")
@RequiredArgsConstructor
public class FranchiseController {

    private final CreateFranchiseUseCase createFranchiseUseCase;
    private final GetMaxStockProductsUseCase getMaxStockProductsUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Franchise create(@RequestBody CreateFranchiseRequest request){
        return createFranchiseUseCase.execute(request.name());
    }

    @GetMapping("/{franchiseId}/products/max-stock")
    public ResponseEntity<List<MaxStockProductResponse>> getMaxStockProducts(
            @PathVariable Long franchiseId) {

        List<MaxStockProductResponse> products =
                getMaxStockProductsUseCase.execute(franchiseId);

        return ResponseEntity.ok(products);
    }
}
