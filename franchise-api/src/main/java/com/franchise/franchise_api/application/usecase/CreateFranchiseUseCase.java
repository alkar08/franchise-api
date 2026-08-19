package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class CreateFranchiseUseCase {

    private final FranchiseRepository  franchiseRepository;

    public Mono<Franchise> execute(String name){
        Franchise franchise = new Franchise();
        franchise.setName(name);
        return franchiseRepository.save(franchise);
    }

}
