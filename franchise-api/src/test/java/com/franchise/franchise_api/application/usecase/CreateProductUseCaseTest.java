package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateProductUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private CreateProductUseCase createProductUseCase;

    @BeforeEach
    void setUp() {
        createProductUseCase =
                new CreateProductUseCase(franchiseRepository);
    }

    @Test
    void shouldCreateProductInBranch() {

        // Arrange
        Long franchiseId = 1L;
        Long branchId = 1L;

        Franchise franchise = new Franchise();
        franchise.setId(franchiseId);
        franchise.setName("Franquicia Test");

        Branch branch = new Branch();
        branch.setId(branchId);
        branch.setName("Sucursal Centro");

        franchise.setBranches(List.of(branch));

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Optional.of(franchise));

        when(franchiseRepository.save(franchise))
                .thenReturn(franchise);

        // Act
        Franchise result = createProductUseCase.execute(
                franchiseId,
                branchId,
                "Producto A",
                10
        );

        // Assert
        assertNotNull(result);

        assertEquals(franchiseId, result.getId());
        assertEquals("Franquicia Test", result.getName());

        assertEquals(1, result.getBranches().size());

        Branch resultBranch = result.getBranches().get(0);

        assertEquals(branchId, resultBranch.getId());
        assertEquals("Sucursal Centro", resultBranch.getName());

        assertEquals(1, resultBranch.getProducts().size());

        Product product = resultBranch.getProducts().get(0);

        assertEquals("Producto A", product.getName());
        assertEquals(10, product.getStock());

        verify(franchiseRepository).findById(franchiseId);
        verify(franchiseRepository).save(franchise);
    }

    @Test
    void shouldThrowExceptionWhenFranchiseDoesNotExist() {

        // Arrange
        Long franchiseId = 99L;
        Long branchId = 1L;

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception =
                assertThrows(
                        ResourceNotFoundException.class,
                        () -> createProductUseCase.execute(
                                franchiseId,
                                branchId,
                                "Producto A",
                                10
                        )
                );

        assertEquals(
                "Franchise not found",
                exception.getMessage()
        );

        verify(franchiseRepository).findById(franchiseId);

        verify(franchiseRepository, never())
                .save(any(Franchise.class));
    }

    @Test
    void shouldThrowExceptionWhenBranchDoesNotExist() {

        // Arrange
        Long franchiseId = 1L;
        Long branchId = 99L;

        Franchise franchise = new Franchise();
        franchise.setId(franchiseId);
        franchise.setName("Franquicia Test");

        Branch branch = new Branch();
        branch.setId(1L);
        branch.setName("Sucursal Centro");

        franchise.setBranches(List.of(branch));

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Optional.of(franchise));

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> createProductUseCase.execute(
                        franchiseId,
                        branchId,
                        "Producto A",
                        10
                )
        );

        assertEquals(
                "Branch not found",
                exception.getMessage()
        );

        verify(franchiseRepository).findById(franchiseId);

        verify(franchiseRepository, never())
                .save(any(Franchise.class));
    }
}