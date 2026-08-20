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


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateProductStockUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private UpdateProductStockUseCase updateProductStockUseCase;

    @Test
    void shouldUpdateProductStockSuccessfully() {

        // Arrange
        Long franchiseId = 1L;
        Long branchId = 1L;
        Long productId = 1L;
        Integer stock = 25;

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

        Product updatedProduct = new Product();
        updatedProduct.setId(productId);
        updatedProduct.setName("Producto A");
        updatedProduct.setStock(stock);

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

        when(productRepository.updateStock(
                productId,
                stock
        )).thenReturn(Mono.just(updatedProduct));

        // Act
        Mono<Product> result = updateProductStockUseCase.execute(
                franchiseId,
                branchId,
                productId,
                stock
        );

        // Assert
        StepVerifier.create(result)
                .assertNext(productResult -> {
                    assertNotNull(productResult);
                    assertEquals(productId, productResult.getId());
                    assertEquals("Producto A", productResult.getName());
                    assertEquals(25, productResult.getStock());
                })
                .verifyComplete();

        // Verify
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
                .updateStock(
                        productId,
                        stock
                );
    }


    @Test
    void shouldThrowExceptionWhenStockIsNull() {

        // Act
        Mono<Product> result = updateProductStockUseCase.execute(
                1L,
                1L,
                1L,
                null
        );

        // Assert
        StepVerifier.create(result)
                .expectErrorMatches(error ->
                        error instanceof IllegalArgumentException &&
                                error.getMessage().equals(
                                        "Stock cannot be null or negative"
                                )
                )
                .verify();

        verifyNoInteractions(
                franchiseRepository,
                branchRepository,
                productRepository
        );
    }


    @Test
    void shouldThrowExceptionWhenStockIsNegative() {

        // Act
        Mono<Product> result = updateProductStockUseCase.execute(
                1L,
                1L,
                1L,
                -5
        );

        // Assert
        StepVerifier.create(result)
                .expectErrorMatches(error ->
                        error instanceof IllegalArgumentException &&
                                error.getMessage().equals(
                                        "Stock cannot be null or negative"
                                )
                )
                .verify();

        verifyNoInteractions(
                franchiseRepository,
                branchRepository,
                productRepository
        );
    }


    @Test
    void shouldThrowExceptionWhenFranchiseDoesNotExist() {

        // Arrange
        when(franchiseRepository.findById(1L))
                .thenReturn(Mono.empty());

        // Act
        Mono<Product> result = updateProductStockUseCase.execute(
                1L,
                1L,
                1L,
                25
        );

        // Assert
        StepVerifier.create(result)
                .expectErrorMatches(error ->
                        error instanceof ResourceNotFoundException &&
                                error.getMessage().equals(
                                        "Franchise not found"
                                )
                )
                .verify();

        verify(franchiseRepository)
                .findById(1L);

        verifyNoInteractions(branchRepository);

        verify(productRepository, never())
                .findByIdAndBranchId(anyLong(), anyLong());

        verify(productRepository, never())
                .updateStock(anyLong(), anyInt());
    }


    @Test
    void shouldThrowExceptionWhenBranchDoesNotBelongToFranchise() {

        // Arrange
        Franchise franchise = new Franchise();
        franchise.setId(1L);
        franchise.setName("Franquicia Test");

        when(franchiseRepository.findById(1L))
                .thenReturn(Mono.just(franchise));

        when(branchRepository.findByIdAndFranchiseId(
                1L,
                1L
        )).thenReturn(Mono.empty());

        // Act
        Mono<Product> result = updateProductStockUseCase.execute(
                1L,
                1L,
                1L,
                25
        );

        // Assert
        StepVerifier.create(result)
                .expectErrorMatches(error ->
                        error instanceof ResourceNotFoundException &&
                                error.getMessage().equals(
                                        "Branch not found in franchise"
                                )
                )
                .verify();

        verify(franchiseRepository)
                .findById(1L);

        verify(branchRepository)
                .findByIdAndFranchiseId(1L, 1L);

        verify(productRepository, never())
                .findByIdAndBranchId(anyLong(), anyLong());

        verify(productRepository, never())
                .updateStock(anyLong(), anyInt());
    }


    @Test
    void shouldThrowExceptionWhenProductDoesNotBelongToBranch() {

        // Arrange
        Franchise franchise = new Franchise();
        franchise.setId(1L);
        franchise.setName("Franquicia Test");

        Branch branch = new Branch();
        branch.setId(1L);
        branch.setName("Sucursal Centro");

        when(franchiseRepository.findById(1L))
                .thenReturn(Mono.just(franchise));

        when(branchRepository.findByIdAndFranchiseId(
                1L,
                1L
        )).thenReturn(Mono.just(branch));

        when(productRepository.findByIdAndBranchId(
                1L,
                1L
        )).thenReturn(Mono.empty());

        // Act
        Mono<Product> result = updateProductStockUseCase.execute(
                1L,
                1L,
                1L,
                25
        );

        // Assert
        StepVerifier.create(result)
                .expectErrorMatches(error ->
                        error instanceof ResourceNotFoundException &&
                                error.getMessage().equals(
                                        "Product not found in branch"
                                )
                )
                .verify();

        verify(franchiseRepository)
                .findById(1L);

        verify(branchRepository)
                .findByIdAndFranchiseId(1L, 1L);

        verify(productRepository)
                .findByIdAndBranchId(1L, 1L);

        verify(productRepository, never())
                .updateStock(anyLong(), anyInt());
    }


    @Test
    void shouldAllowStockZero() {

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

        Product updatedProduct = new Product();
        updatedProduct.setId(productId);
        updatedProduct.setName("Producto A");
        updatedProduct.setStock(0);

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

        when(productRepository.updateStock(
                productId,
                0
        )).thenReturn(Mono.just(updatedProduct));

        // Act
        Mono<Product> result = updateProductStockUseCase.execute(
                franchiseId,
                branchId,
                productId,
                0
        );

        // Assert
        StepVerifier.create(result)
                .assertNext(productResult -> {
                    assertNotNull(productResult);
                    assertEquals(productId, productResult.getId());
                    assertEquals("Producto A", productResult.getName());
                    assertEquals(0, productResult.getStock());
                })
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
                .updateStock(
                        productId,
                        0
                );
    }
}
