package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.repository.BranchRepository;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateBranchUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private CreateBranchUseCase createBranchUseCase;

    @Test
    void shouldCreateBranchInFranchise() {

        // Arrange
        Long franchiseId = 1L;
        String branchName = "Sucursal Centro";

        Franchise franchise = new Franchise();
        franchise.setId(franchiseId);
        franchise.setName("Franchise Test");

        Branch savedBranch = new Branch();
        savedBranch.setId(1L);
        savedBranch.setName(branchName);

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Mono.just(franchise));

        when(branchRepository.save(
                eq(franchiseId),
                any(Branch.class)
        )).thenReturn(Mono.just(savedBranch));

        // Act
        Mono<Branch> result =
                createBranchUseCase.execute(
                        franchiseId,
                        branchName
                );

        // Assert
        StepVerifier.create(result)
                .assertNext(branch -> {

                    assertEquals(
                            1L,
                            branch.getId()
                    );

                    assertEquals(
                            branchName,
                            branch.getName()
                    );
                })
                .verifyComplete();

        verify(franchiseRepository)
                .findById(franchiseId);

        verify(branchRepository)
                .save(
                        eq(franchiseId),
                        any(Branch.class)
                );
    }

    @Test
    void shouldThrowExceptionWhenFranchiseDoesNotExist() {

        // Arrange
        Long franchiseId = 99L;
        String branchName = "Sucursal Centro";

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Mono.empty());

        // Act
        Mono<Branch> result =
                createBranchUseCase.execute(
                        franchiseId,
                        branchName
                );

        // Assert
        StepVerifier.create(result)
                .expectErrorMatches(error ->
                        error instanceof ResourceNotFoundException
                                && error.getMessage()
                                .equals("Franchise not found")
                )
                .verify();

        verify(franchiseRepository)
                .findById(franchiseId);

        verify(branchRepository, never())
                .save(
                        anyLong(),
                        any(Branch.class)
                );
    }
}
