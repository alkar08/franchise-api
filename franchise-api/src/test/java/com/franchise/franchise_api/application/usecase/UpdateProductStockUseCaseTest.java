package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.model.Product;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateProductStockUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private UpdateProductStockUseCase updateProductStockUseCase;

    @Test
    void shouldUpdateProductStockSuccessfully() {

        // Arrange
        Product product = new Product();
        product.setId(1L);
        product.setName("Producto A");
        product.setStock(10);

        Branch branch = new Branch();
        branch.setId(1L);
        branch.setName("Sucursal Centro");
        branch.setProducts(List.of(product));

        Franchise franchise = new Franchise();
        franchise.setId(1L);
        franchise.setName("Franquicia Test");
        franchise.setBranches(List.of(branch));

        Product updatedProduct = new Product();
        updatedProduct.setId(1L);
        updatedProduct.setName("Producto A");
        updatedProduct.setStock(25);

        when(franchiseRepository.findById(1L))
                .thenReturn(Mono.just(franchise));

        when(productRepository.updateStock(1L, 25))
                .thenReturn(Mono.just(updatedProduct));

        // Act
        Mono<Product> result = updateProductStockUseCase.execute(
                1L,
                1L,
                1L,
                25
        );

        // Assert
        StepVerifier.create(result)
                .assertNext(productResult -> {
                    assertNotNull(productResult);
                    assertEquals(1L, productResult.getId());
                    assertEquals("Producto A", productResult.getName());
                    assertEquals(25, productResult.getStock());
                })
                .verifyComplete();

        verify(franchiseRepository).findById(1L);
        verify(productRepository).updateStock(1L, 25);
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

        verifyNoInteractions(franchiseRepository);
        verifyNoInteractions(productRepository);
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

        verifyNoInteractions(franchiseRepository);
        verifyNoInteractions(productRepository);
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

        verify(franchiseRepository).findById(1L);

        verify(productRepository, never())
                .updateStock(anyLong(), anyInt());
    }


    @Test
    void shouldThrowExceptionWhenBranchDoesNotBelongToFranchise() {

        // Arrange
        Branch branch = new Branch();
        branch.setId(2L);
        branch.setName("Sucursal Norte");

        Franchise franchise = new Franchise();
        franchise.setId(1L);
        franchise.setName("Franquicia Test");
        franchise.setBranches(List.of(branch));

        when(franchiseRepository.findById(1L))
                .thenReturn(Mono.just(franchise));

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

        verify(franchiseRepository).findById(1L);

        verify(productRepository, never())
                .updateStock(anyLong(), anyInt());
    }


    @Test
    void shouldThrowExceptionWhenProductDoesNotBelongToBranch() {

        // Arrange
        Product product = new Product();
        product.setId(2L);
        product.setName("Producto B");
        product.setStock(10);

        Branch branch = new Branch();
        branch.setId(1L);
        branch.setName("Sucursal Centro");
        branch.setProducts(List.of(product));

        Franchise franchise = new Franchise();
        franchise.setId(1L);
        franchise.setName("Franquicia Test");
        franchise.setBranches(List.of(branch));

        when(franchiseRepository.findById(1L))
                .thenReturn(Mono.just(franchise));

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

        verify(franchiseRepository).findById(1L);

        verify(productRepository, never())
                .updateStock(anyLong(), anyInt());
    }


    @Test
    void shouldAllowStockZero() {

        // Arrange
        Product product = new Product();
        product.setId(1L);
        product.setName("Producto A");
        product.setStock(10);

        Branch branch = new Branch();
        branch.setId(1L);
        branch.setName("Sucursal Centro");
        branch.setProducts(List.of(product));

        Franchise franchise = new Franchise();
        franchise.setId(1L);
        franchise.setName("Franquicia Test");
        franchise.setBranches(List.of(branch));

        Product updatedProduct = new Product();
        updatedProduct.setId(1L);
        updatedProduct.setName("Producto A");
        updatedProduct.setStock(0);

        when(franchiseRepository.findById(1L))
                .thenReturn(Mono.just(franchise));

        when(productRepository.updateStock(1L, 0))
                .thenReturn(Mono.just(updatedProduct));

        // Act
        Mono<Product> result = updateProductStockUseCase.execute(
                1L,
                1L,
                1L,
                0
        );

        // Assert
        StepVerifier.create(result)
                .assertNext(productResult -> {
                    assertNotNull(productResult);
                    assertEquals(1L, productResult.getId());
                    assertEquals(0, productResult.getStock());
                })
                .verifyComplete();

        verify(franchiseRepository).findById(1L);
        verify(productRepository).updateStock(1L, 0);
    }
}
