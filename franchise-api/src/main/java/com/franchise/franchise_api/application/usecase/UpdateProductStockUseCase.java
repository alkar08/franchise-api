package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.domain.repository.ProductRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateProductStockUseCase {

    private final FranchiseRepository franchiseRepository;
    private final ProductRepository productRepository;

    public Product execute(
            Long franchiseId,
            Long branchId,
            Long productId,
            Integer stock) {

        // 1. Validar stock
        if (stock == null || stock < 0) {
            throw new IllegalArgumentException(
                    "Stock cannot be null or negative");
        }

        // 2. Buscar franquicia
        Franchise franchise = franchiseRepository.findById(franchiseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Franchise not found"));

        // 3. Buscar sucursal dentro de la franquicia
        Branch branch = franchise.getBranches()
                .stream()
                .filter(b -> b.getId().equals(branchId))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Branch not found in franchise"));

        // 4. Verificar que el producto pertenece a la sucursal
        boolean productBelongsToBranch = branch.getProducts()
                .stream()
                .anyMatch(product ->
                        product.getId().equals(productId));

        if (!productBelongsToBranch) {
            throw new ResourceNotFoundException(
                    "Product not found in branch");
        }

        // 5. Actualizar stock
        return productRepository.updateStock(productId, stock);
    }
}
