package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateProductStockUseCase {

    private final ProductRepository productRepository;
    public Product execute(Long productId, Integer stock) {

        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }

        return productRepository.updateStock(productId, stock);
    }
}
