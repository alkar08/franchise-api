package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CreateBranchUseCaseTest {
    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private CreateBranchUseCase createBranchUseCase;

    @Test
    void shouldCreateAndAddBranchToFranchise() {

        Long franchiseId = 1L;
        String branchName = "Sucursal Centro";

        Franchise franchise = new Franchise();
        franchise.setId(franchiseId);
        franchise.setName("Franchise Test");

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Mono.just(franchise));

        when(franchiseRepository.save(franchise))
                .thenReturn(Mono.just(franchise));

        Mono<Franchise> result =
                createBranchUseCase.execute(franchiseId, branchName);

        StepVerifier.create(result)
                .assertNext(savedFranchise -> {

                    assertEquals(1, savedFranchise.getBranches().size());

                    assertEquals(
                            branchName,
                            savedFranchise.getBranches()
                                    .get(0)
                                    .getName()
                    );
                })
                .verifyComplete();

        verify(franchiseRepository).findById(franchiseId);
        verify(franchiseRepository).save(franchise);
    }
}
