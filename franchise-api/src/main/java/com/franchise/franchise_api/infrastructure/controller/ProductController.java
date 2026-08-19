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

@RestController
@RequestMapping("/api/franchises")
@RequiredArgsConstructor
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;
    private final UpdateProductStockUseCase updateProductStockUseCase;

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

    @DeleteMapping("/{franchiseId}/branches/{branchId}/products/{productId}")
    public ResponseEntity<Franchise> deleteProduct(
            @PathVariable Long franchiseId,
            @PathVariable Long branchId,
            @PathVariable Long productId) {

        Franchise franchise = deleteProductUseCase.execute(
                franchiseId,
                branchId,
                productId
        );

        return ResponseEntity.ok(franchise);
    }

    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/stock")
    public ResponseEntity<Product> updateStock(
            @PathVariable Long franchiseId,
            @PathVariable Long branchId,
            @PathVariable Long productId,
            @RequestBody UpdateProductStockRequest request) {

        Product product = updateProductStockUseCase.execute(
                franchiseId,
                branchId,
                productId,
                request.stock()
        );

        return ResponseEntity.ok(product);
    }
}
