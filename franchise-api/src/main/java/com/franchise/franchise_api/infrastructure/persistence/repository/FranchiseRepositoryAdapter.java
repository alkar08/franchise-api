package com.franchise.franchise_api.infrastructure.persistence.repository;

import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.infrastructure.persistence.entity.FranchiseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class FranchiseRepositoryAdapter implements FranchiseRepository {

    private final FranchiseJpaRepository franchiseJpaRepository;
    @Override
    public Franchise save(Franchise franchise) {
        FranchiseEntity entity = new FranchiseEntity();
        entity.setName(franchise.getName());

        FranchiseEntity saved = franchiseJpaRepository.save(entity);
        Franchise result = new Franchise();
        result.setId(saved.getId());
        result.setName(saved.getName());
        return result;
    }

    @Override
    public Optional<Franchise> findById(Long id) {
        return franchiseJpaRepository.findById(id)
                .map(entity -> {
                    Franchise franchise = new Franchise();
                    franchise.setId(entity.getId());
                    franchise.setName(entity.getName());
                    return franchise;
                });
    }

    @Override
    public List<Franchise> findAll() {
        return franchiseJpaRepository.findAll()
                .stream()
                .map(entity -> {
                    Franchise franchise = new Franchise();
                    franchise.setId(entity.getId());
                    franchise.setName(entity.getName());
                    return franchise;
                })
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        franchiseJpaRepository.deleteById(id);
    }
}
