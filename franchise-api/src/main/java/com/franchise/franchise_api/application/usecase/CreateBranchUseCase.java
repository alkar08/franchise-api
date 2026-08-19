package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateBranchUseCase {

    private final FranchiseRepository franchiseRepository;

    public Franchise execute(Long franchiseId, String name) {

        Franchise franchise = franchiseRepository.findById(franchiseId)
                .orElseThrow(() -> new ResourceNotFoundException("Franchise not found"));

        Branch branch = new Branch();
        branch.setName(name);

        franchise.addBranch(branch);

        return franchiseRepository.save(franchise);
    }
}
