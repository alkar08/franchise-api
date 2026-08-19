package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CreateBranchUseCaseTest {
    @Mock
    private FranchiseRepository franchiseRepository;

    private CreateBranchUseCase createBranchUseCase;

    @BeforeEach
    void setUp() {
        createBranchUseCase = new CreateBranchUseCase(franchiseRepository);
    }

    @Test
    void shouldCreateAndAddBranchToFranchise() {

        Long franchiseId = 1L;
        String branchName = "Sucursal Centro";

        Franchise franchise = new Franchise();
        franchise.setId(franchiseId);
        franchise.setName("Franchise Test");

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Optional.of(franchise));

        when(franchiseRepository.save(franchise))
                .thenReturn(franchise);

        Franchise result = createBranchUseCase.execute(franchiseId, branchName);

        assertEquals(1, result.getBranches().size());
        assertEquals(branchName, result.getBranches().get(0).getName());

        verify(franchiseRepository).save(franchise);
    }
}
