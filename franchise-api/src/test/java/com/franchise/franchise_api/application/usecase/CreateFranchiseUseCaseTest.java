package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CreateFranchiseUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private CreateFranchiseUseCase createFranchiseUseCase;

    @Test
    void shouldCreateAndSaveFranchise() {

        String franchiseName = "Franchise Test";

        Franchise savedFranchise = new Franchise();
        savedFranchise.setName(franchiseName);

        when(franchiseRepository.save(any(Franchise.class)))
                .thenReturn(Mono.just(savedFranchise));

        Mono<Franchise> result =
                createFranchiseUseCase.execute(franchiseName);

        StepVerifier.create(result)
                .assertNext(franchise -> {
                    assertEquals(
                            franchiseName,
                            franchise.getName()
                    );
                })
                .verifyComplete();

        verify(franchiseRepository).save(any(Franchise.class));
    }
}
