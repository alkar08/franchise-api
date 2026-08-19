package com.franchise.franchise_api.domain.repository;

import com.franchise.franchise_api.domain.model.Franchise;

import java.util.List;
import java.util.Optional;

public interface FranchiseRepository {
    Franchise save(Franchise franchise);
    Optional<Franchise> findById(Long id);
    List<Franchise> findAll();
    void deleteById(Long id);
    /*
    Franchise updateProductStock(
            Long franchiseId,
            Long branchId,
            Long productId,
            Integer stock);
     */

}
