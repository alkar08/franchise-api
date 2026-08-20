package com.franchise.franchise_api.infrastructure.controller;

import com.franchise.franchise_api.application.usecase.CreateProductUseCase;
import com.franchise.franchise_api.application.usecase.DeleteProductUseCase;
import com.franchise.franchise_api.application.usecase.UpdateProductStockUseCase;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.infrastructure.controller.dto.CreateProductRequest;
import com.franchise.franchise_api.infrastructure.controller.dto.UpdateProductStockRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises")
@RequiredArgsConstructor
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;
    private final UpdateProductStockUseCase updateProductStockUseCase;

    @PostMapping("/{franchiseId}/branches/{branchId}/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ResponseEntity<Franchise>> createProduct(
            @PathVariable Long franchiseId,
            @PathVariable Long branchId,
            @RequestBody CreateProductRequest request) {

        return createProductUseCase.execute(
                franchiseId,
                branchId,
                request.name(),
                request.stock()
        ).map(franchise ->
                ResponseEntity.status(HttpStatus.CREATED)
                        .body(franchise)
        );
    }

    @DeleteMapping("/{franchiseId}/branches/{branchId}/products/{productId}")
    public Mono<ResponseEntity<Franchise>> deleteProduct(
            @PathVariable Long franchiseId,
            @PathVariable Long branchId,
            @PathVariable Long productId) {

        return deleteProductUseCase.execute(
                franchiseId,
                branchId,
                productId
        ).map(ResponseEntity::ok);
    }

    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/stock")
    public Mono<ResponseEntity<Product>> updateStock(
            @PathVariable Long franchiseId,
            @PathVariable Long branchId,
            @PathVariable Long productId,
            @RequestBody UpdateProductStockRequest request) {

        return updateProductStockUseCase.execute(
                franchiseId,
                branchId,
                productId,
                request.stock()
        ).map(ResponseEntity::ok);
    }
}
