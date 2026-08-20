package com.franchise.franchise_api.infrastructure.controller;

import com.franchise.franchise_api.application.usecase.CreateBranchUseCase;
import com.franchise.franchise_api.application.usecase.UpdateBranchNameUseCase;
import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.infrastructure.controller.dto.CreateBranchRequest;
import com.franchise.franchise_api.infrastructure.controller.dto.UpdateNameRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/franchises")
@RequiredArgsConstructor
public class BranchController {

    private final CreateBranchUseCase createBranchUseCase;
    private final UpdateBranchNameUseCase updateBranchNameUseCase;

    @PostMapping("/{franchiseId}/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Branch> createBranch(
            @PathVariable Long franchiseId,
            @RequestBody CreateBranchRequest request) {

        return createBranchUseCase.execute(
                        franchiseId,
                        request.name()
                );

    }
    @PatchMapping("/{franchiseId}/branches/{branchId}")
    public Mono<Branch> updateBranchName(
            @PathVariable Long franchiseId,
            @PathVariable Long branchId,
            @RequestBody UpdateNameRequest request) {

        return updateBranchNameUseCase.execute(
                franchiseId,
                branchId,
                request.name()
        );
    }
}
