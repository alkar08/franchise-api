package com.franchise.franchise_api.infrastructure.controller;

import com.franchise.franchise_api.application.usecase.CreateBranchUseCase;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.infrastructure.controller.dto.CreateBranchRequest;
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

    @PostMapping("/{franchiseId}/branches")
    public Mono<ResponseEntity<Franchise>> createBranch(
            @PathVariable Long franchiseId,
            @RequestBody CreateBranchRequest request) {

        return createBranchUseCase.execute(
                        franchiseId,
                        request.name()
                )
                .map(franchise ->
                        ResponseEntity.status(HttpStatus.CREATED)
                                .body(franchise)
                );
    }
}
