package com.franchise.franchise_api.infrastructure.controller;

import com.franchise.franchise_api.application.usecase.CreateFranchiseUseCase;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.infrastructure.controller.dto.CreateFranchiseRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/franchises")
@RequiredArgsConstructor
public class FranchiseController {

    private final CreateFranchiseUseCase createFranchiseUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Franchise create(@RequestBody CreateFranchiseRequest request){
        return createFranchiseUseCase.execute(request.name());
    }
}
