package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.application.dto.MaxStockProductResponse;
import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;

import java.util.Comparator;
import java.util.List;

@RequiredArgsConstructor
public class GetMaxStockProductsUseCase {
    private final FranchiseRepository franchiseRepository;

    public List<MaxStockProductResponse> execute(Long franchiseId) {

        Franchise franchise = franchiseRepository.findById(franchiseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Franchise not found"));

        return franchise.getBranches()
                .stream()
                .filter(branch -> !branch.getProducts().isEmpty())
                .map(this::getMaxStockProduct)
                .toList();
    }

    private MaxStockProductResponse getMaxStockProduct(Branch branch) {

        Product product = branch.getProducts()
                .stream()
                .max(Comparator.comparing(Product::getStock))
                .orElseThrow();

        return new MaxStockProductResponse(
                branch.getId(),
                branch.getName(),
                product.getId(),
                product.getName(),
                product.getStock()
        );
    }
}
