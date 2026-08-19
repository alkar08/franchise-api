package com.franchise.franchise_api.infrastructure.persistence.repository;

import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.infrastructure.persistence.entity.BranchEntity;
import com.franchise.franchise_api.infrastructure.persistence.entity.FranchiseEntity;
import com.franchise.franchise_api.infrastructure.persistence.entity.ProductEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class FranchiseRepositoryAdapter implements FranchiseRepository {

    private final FranchiseR2dbcRepository franchiseR2dbcRepository;

    @Override
    public Mono<Franchise> save(Franchise franchise) {

        FranchiseEntity entity = toEntity(franchise);

        return franchiseR2dbcRepository.save(entity)
                .map(this::toDomain);
    }

    @Override
    public Mono<Franchise> findById(Long id) {

        return franchiseR2dbcRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public Flux<Franchise> findAll() {

        return franchiseR2dbcRepository.findAll()
                .map(this::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {

        return franchiseR2dbcRepository.deleteById(id);
    }

    // =========================================================
    // ENTITY -> DOMAIN
    // =========================================================

    private Franchise toDomain(FranchiseEntity entity) {

        Franchise franchise = new Franchise();

        franchise.setId(entity.getId());
        franchise.setName(entity.getName());

        return franchise;
    }

    // =========================================================
    // DOMAIN -> ENTITY
    // =========================================================

    private FranchiseEntity toEntity(Franchise franchise) {

        FranchiseEntity entity = new FranchiseEntity();

        entity.setId(franchise.getId());
        entity.setName(franchise.getName());

        return entity;
    }
/*
 private Branch toDomain(BranchEntity entity) {

        Branch branch = new Branch();

        branch.setId(entity.getId());
        branch.setName(entity.getName());

        List<Product> products = entity.getProducts()
                .stream()
                .map(this::toDomain)
                .toList();

        branch.setProducts(new ArrayList<>(products));

        return branch;
    }

    private BranchEntity toEntity(
            Branch branch,
            FranchiseEntity franchiseEntity) {

        BranchEntity entity = new BranchEntity();

        entity.setId(branch.getId());
        entity.setName(branch.getName());
        entity.setFranchiseEntity(franchiseEntity);

        List<ProductEntity> products = branch.getProducts()
                .stream()
                .map(product -> toEntity(product, entity))
                .toList();

        entity.setProducts(new ArrayList<>(products));

        return entity;
    }
        private ProductEntity toEntity(
            Product product,
            BranchEntity branchEntity) {

        ProductEntity entity = new ProductEntity();

        entity.setId(product.getId());
        entity.setName(product.getName());
        entity.setStock(product.getStock());
        entity.setBranch(branchEntity);

        return entity;
    }

 */


    private Product toDomain(ProductEntity entity) {

        Product product = new Product();

        product.setId(entity.getId());
        product.setName(entity.getName());
        product.setStock(entity.getStock());

        return product;
    }

}
