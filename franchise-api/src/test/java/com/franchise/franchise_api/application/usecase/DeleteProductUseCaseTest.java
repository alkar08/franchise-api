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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteProductUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private DeleteProductUseCase deleteProductUseCase;

    @BeforeEach
    void setUp() {
        deleteProductUseCase =
                new DeleteProductUseCase(franchiseRepository);
    }

    @Test
    void shouldDeleteProductFromBranch() {

        // Arrange
        Long franchiseId = 1L;
        Long branchId = 1L;
        Long productId = 1L;

        Franchise franchise = new Franchise();
        franchise.setId(franchiseId);
        franchise.setName("Franquicia Test");

        Branch branch = new Branch();
        branch.setId(branchId);
        branch.setName("Sucursal Centro");

        Product product = new Product();
        product.setId(productId);
        product.setName("Producto A");
        product.setStock(10);

        branch.setProducts(
                new ArrayList<>(List.of(product))
        );

        franchise.setBranches(
                new ArrayList<>(List.of(branch))
        );

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Optional.of(franchise));

        when(franchiseRepository.save(franchise))
                .thenReturn(franchise);

        // Act
        Franchise result = deleteProductUseCase.execute(
                franchiseId,
                branchId,
                productId
        );

        // Assert
        assertNotNull(result);

        assertEquals(1, result.getBranches().size());

        Branch resultBranch = result.getBranches().get(0);

        assertTrue(resultBranch.getProducts().isEmpty());

        verify(franchiseRepository)
                .findById(franchiseId);

        verify(franchiseRepository)
                .save(franchise);
    }

    @Test
    void shouldThrowExceptionWhenFranchiseDoesNotExist() {

        Long franchiseId = 99L;
        Long branchId = 1L;
        Long productId = 1L;

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(
                        ResourceNotFoundException.class,
                        () -> deleteProductUseCase.execute(
                                franchiseId,
                                branchId,
                                productId
                        )
                );

        assertEquals(
                "Franchise not found",
                exception.getMessage()
        );

        verify(franchiseRepository)
                .findById(franchiseId);

        verify(franchiseRepository, never())
                .save(any(Franchise.class));
    }
    @Test
    void shouldThrowExceptionWhenBranchDoesNotExist() {

        Long franchiseId = 1L;
        Long branchId = 99L;
        Long productId = 1L;

        Franchise franchise = new Franchise();
        franchise.setId(franchiseId);
        franchise.setName("Franquicia Test");

        Branch branch = new Branch();
        branch.setId(1L);
        branch.setName("Sucursal Centro");

        franchise.setBranches(
                new ArrayList<>(List.of(branch))
        );

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Optional.of(franchise));

        ResourceNotFoundException exception =
                assertThrows(
                        ResourceNotFoundException.class,
                        () -> deleteProductUseCase.execute(
                                franchiseId,
                                branchId,
                                productId
                        )
                );

        assertEquals(
                "Branch not found",
                exception.getMessage()
        );

        verify(franchiseRepository, never())
                .save(any(Franchise.class));
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {

        // Arrange
        Long franchiseId = 1L;
        Long branchId = 1L;
        Long productId = 99L;

        Product product = new Product();
        product.setId(1L);
        product.setName("Producto A");
        product.setStock(10);

        Branch branch = new Branch();
        branch.setId(branchId);
        branch.setName("Sucursal Centro");
        branch.setProducts(new ArrayList<>(List.of(product)));

        Franchise franchise = new Franchise();
        franchise.setId(franchiseId);
        franchise.setName("Franquicia Test");
        franchise.setBranches(new ArrayList<>(List.of(branch)));

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Optional.of(franchise));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> deleteProductUseCase.execute(
                        franchiseId,
                        branchId,
                        productId
                )
        );

        assertEquals(
                "Product not found",
                exception.getMessage()
        );

        verify(franchiseRepository)
                .findById(franchiseId);

        verify(franchiseRepository, never())
                .save(any(Franchise.class));
    }
}