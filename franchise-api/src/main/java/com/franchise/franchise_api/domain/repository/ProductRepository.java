package com.franchise.franchise_api.domain.repository;
import com.franchise.franchise_api.domain.model.Product;

import java.util.Optional;

public interface ProductRepository {
    Optional<Product> findById(Long id);
    Product save(Product product);
    Product updateStock(Long productId, Integer stock);
}
