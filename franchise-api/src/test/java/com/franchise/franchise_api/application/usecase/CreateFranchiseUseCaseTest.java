package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CreateFranchiseUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;
    private CreateFranchiseUseCase createFranchiseUseCase;

    @BeforeEach
    void setUp(){
        createFranchiseUseCase = new CreateFranchiseUseCase(franchiseRepository);
    }

    @Test
    void shouldCreateAndSaveFranchise() {
        String franchiseName = "Franchise Test";

        Franchise savedFranchise = new Franchise();
        savedFranchise.setName(franchiseName);

        when(franchiseRepository.save(any(Franchise.class)))
                .thenReturn(savedFranchise);

        Franchise result = createFranchiseUseCase.execute(franchiseName);

        assertEquals(franchiseName, result.getName());

        verify(franchiseRepository).save(any(Franchise.class));
    }
}
