package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.BranchRepository;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.domain.repository.ProductRepository;
import com.franchise.franchise_api.infrastructure.controller.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteProductUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private DeleteProductUseCase deleteProductUseCase;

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

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Mono.just(franchise));

        when(branchRepository.findByIdAndFranchiseId(
                branchId,
                franchiseId
        )).thenReturn(Mono.just(branch));

        when(productRepository.findByIdAndBranchId(
                productId,
                branchId
        )).thenReturn(Mono.just(product));

        when(productRepository.deleteById(productId))
                .thenReturn(Mono.empty());

        // Act
        Mono<Void> result =
                deleteProductUseCase.execute(
                        franchiseId,
                        branchId,
                        productId
                );

        // Assert
        StepVerifier.create(result)
                .verifyComplete();

        verify(franchiseRepository)
                .findById(franchiseId);

        verify(branchRepository)
                .findByIdAndFranchiseId(
                        branchId,
                        franchiseId
                );

        verify(productRepository)
                .findByIdAndBranchId(
                        productId,
                        branchId
                );

        verify(productRepository)
                .deleteById(productId);
    }

    @Test
    void shouldThrowExceptionWhenFranchiseDoesNotExist() {

        // Arrange
        Long franchiseId = 99L;
        Long branchId = 1L;
        Long productId = 1L;

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Mono.empty());

        // Act
        Mono<Void> result =
                deleteProductUseCase.execute(
                        franchiseId,
                        branchId,
                        productId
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
                .findByIdAndFranchiseId(
                        anyLong(),
                        anyLong()
                );

        verify(productRepository, never())
                .findByIdAndBranchId(
                        anyLong(),
                        anyLong()
                );

        verify(productRepository, never())
                .deleteById(anyLong());
    }

    @Test
    void shouldThrowExceptionWhenBranchDoesNotExist() {

        // Arrange
        Long franchiseId = 1L;
        Long branchId = 99L;
        Long productId = 1L;

        Franchise franchise = new Franchise();
        franchise.setId(franchiseId);
        franchise.setName("Franquicia Test");

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Mono.just(franchise));

        when(branchRepository.findByIdAndFranchiseId(
                branchId,
                franchiseId
        )).thenReturn(Mono.empty());

        // Act
        Mono<Void> result =
                deleteProductUseCase.execute(
                        franchiseId,
                        branchId,
                        productId
                );

        // Assert
        StepVerifier.create(result)
                .expectErrorMatches(error ->
                        error instanceof ResourceNotFoundException
                                && error.getMessage()
                                .equals("Branch not found")
                )
                .verify();

        verify(franchiseRepository)
                .findById(franchiseId);

        verify(branchRepository)
                .findByIdAndFranchiseId(
                        branchId,
                        franchiseId
                );

        verify(productRepository, never())
                .findByIdAndBranchId(
                        anyLong(),
                        anyLong()
                );

        verify(productRepository, never())
                .deleteById(anyLong());
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {

        // Arrange
        Long franchiseId = 1L;
        Long branchId = 1L;
        Long productId = 99L;

        Franchise franchise = new Franchise();
        franchise.setId(franchiseId);
        franchise.setName("Franquicia Test");

        Branch branch = new Branch();
        branch.setId(branchId);
        branch.setName("Sucursal Centro");

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Mono.just(franchise));

        when(branchRepository.findByIdAndFranchiseId(
                branchId,
                franchiseId
        )).thenReturn(Mono.just(branch));

        when(productRepository.findByIdAndBranchId(
                productId,
                branchId
        )).thenReturn(Mono.empty());

        // Act
        Mono<Void> result =
                deleteProductUseCase.execute(
                        franchiseId,
                        branchId,
                        productId
                );

        // Assert
        StepVerifier.create(result)
                .expectErrorMatches(error ->
                        error instanceof ResourceNotFoundException
                                && error.getMessage()
                                .equals("Product not found")
                )
                .verify();

        verify(franchiseRepository)
                .findById(franchiseId);

        verify(branchRepository)
                .findByIdAndFranchiseId(
                        branchId,
                        franchiseId
                );

        verify(productRepository)
                .findByIdAndBranchId(
                        productId,
                        branchId
                );

        verify(productRepository, never())
                .deleteById(anyLong());
    }
}