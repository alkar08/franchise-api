package com.franchise.franchise_api.infrastructure.controller;

import com.franchise.franchise_api.application.usecase.CreateProductUseCase;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.infrastructure.controller.dto.CreateProductRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/franchises")
@RequiredArgsConstructor
public class ProductController {
    private final CreateProductUseCase createProductUseCase;

    @PostMapping("/{franchiseId}/branches/{branchId}/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Franchise> createProduct(
            @PathVariable Long franchiseId,
            @PathVariable Long branchId,
            @RequestBody CreateProductRequest request) {

        Franchise franchise = createProductUseCase.execute(
                franchiseId,
                branchId,
                request.name(),
                request.stock()
        );

        return ResponseEntity.ok(franchise);

    }
}
