package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.application.dto.MaxStockProductResponse;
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
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetMaxStockProductsUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private GetMaxStockProductsUseCase getMaxStockProductsUseCase;


    @Test
    void shouldReturnProductWithHighestStockForEachBranch() {

        // Arrange

        Branch branchCentro = new Branch();
        branchCentro.setId(1L);
        branchCentro.setName("Sucursal Centro");

        Branch branchNorte = new Branch();
        branchNorte.setId(2L);
        branchNorte.setName("Sucursal Norte");

        Franchise franchise = new Franchise();
        franchise.setId(1L);
        franchise.setName("Franquicia Test");

        Product productA = new Product();
        productA.setId(1L);
        productA.setName("Producto A");
        productA.setStock(10);

        Product productB = new Product();
        productB.setId(2L);
        productB.setName("Producto B");
        productB.setStock(50);

        Product productC = new Product();
        productC.setId(3L);
        productC.setName("Producto C");
        productC.setStock(30);

        Product productD = new Product();
        productD.setId(4L);
        productD.setName("Producto D");
        productD.setStock(80);

        when(franchiseRepository.findById(1L))
                .thenReturn(Mono.just(franchise));

        when(branchRepository.findByFranchiseId(1L))
                .thenReturn(Flux.just(
                        branchCentro,
                        branchNorte
                ));

        when(productRepository.findByBranchId(1L))
                .thenReturn(Flux.just(
                        productA,
                        productB
                ));

        when(productRepository.findByBranchId(2L))
                .thenReturn(Flux.just(
                        productC,
                        productD
                ));

        // Act

        Flux<MaxStockProductResponse> result =
                getMaxStockProductsUseCase.execute(1L);

        // Assert

        StepVerifier.create(result)

                .assertNext(response -> {
                    assertEquals(
                            new MaxStockProductResponse(
                                    1L,
                                    "Sucursal Centro",
                                    2L,
                                    "Producto B",
                                    50
                            ),
                            response
                    );
                })

                .assertNext(response -> {
                    assertEquals(
                            new MaxStockProductResponse(
                                    2L,
                                    "Sucursal Norte",
                                    4L,
                                    "Producto D",
                                    80
                            ),
                            response
                    );
                })

                .verifyComplete();

        verify(franchiseRepository)
                .findById(1L);

        verify(branchRepository)
                .findByFranchiseId(1L);

        verify(productRepository)
                .findByBranchId(1L);

        verify(productRepository)
                .findByBranchId(2L);
    }


    @Test
    void shouldIgnoreBranchesWithoutProducts() {

        // Arrange

        Branch branchWithProducts = new Branch();
        branchWithProducts.setId(1L);
        branchWithProducts.setName("Sucursal Centro");

        Branch emptyBranch = new Branch();
        emptyBranch.setId(2L);
        emptyBranch.setName("Sucursal Norte");

        Franchise franchise = new Franchise();
        franchise.setId(1L);
        franchise.setName("Franquicia Test");

        Product product = new Product();
        product.setId(1L);
        product.setName("Producto A");
        product.setStock(20);

        when(franchiseRepository.findById(1L))
                .thenReturn(Mono.just(franchise));

        when(branchRepository.findByFranchiseId(1L))
                .thenReturn(Flux.just(
                        branchWithProducts,
                        emptyBranch
                ));

        when(productRepository.findByBranchId(1L))
                .thenReturn(Flux.just(product));

        when(productRepository.findByBranchId(2L))
                .thenReturn(Flux.empty());

        // Act

        Flux<MaxStockProductResponse> result =
                getMaxStockProductsUseCase.execute(1L);

        // Assert

        StepVerifier.create(result)

                .assertNext(response -> {
                    assertEquals(
                            new MaxStockProductResponse(
                                    1L,
                                    "Sucursal Centro",
                                    1L,
                                    "Producto A",
                                    20
                            ),
                            response
                    );
                })

                .verifyComplete();

        verify(franchiseRepository)
                .findById(1L);

        verify(branchRepository)
                .findByFranchiseId(1L);

        verify(productRepository)
                .findByBranchId(1L);

        verify(productRepository)
                .findByBranchId(2L);
    }


    @Test
    void shouldThrowExceptionWhenFranchiseDoesNotExist() {

        // Arrange

        when(franchiseRepository.findById(1L))
                .thenReturn(Mono.empty());

        // Act

        Flux<MaxStockProductResponse> result =
                getMaxStockProductsUseCase.execute(1L);

        // Assert

        StepVerifier.create(result)

                .expectErrorMatches(error ->
                        error instanceof ResourceNotFoundException
                                && error.getMessage().equals(
                                "Franchise not found"
                        )
                )

                .verify();

        verify(franchiseRepository)
                .findById(1L);

        verifyNoInteractions(
                branchRepository,
                productRepository
        );
    }


    @Test
    void shouldReturnOnlyProductWithHighestStock() {

        // Arrange

        Branch branch = new Branch();
        branch.setId(1L);
        branch.setName("Sucursal Centro");

        Franchise franchise = new Franchise();
        franchise.setId(1L);
        franchise.setName("Franquicia Test");

        Product productA = new Product();
        productA.setId(1L);
        productA.setName("Producto A");
        productA.setStock(5);

        Product productB = new Product();
        productB.setId(2L);
        productB.setName("Producto B");
        productB.setStock(100);

        Product productC = new Product();
        productC.setId(3L);
        productC.setName("Producto C");
        productC.setStock(25);

        when(franchiseRepository.findById(1L))
                .thenReturn(Mono.just(franchise));

        when(branchRepository.findByFranchiseId(1L))
                .thenReturn(Flux.just(branch));

        when(productRepository.findByBranchId(1L))
                .thenReturn(Flux.just(
                        productA,
                        productB,
                        productC
                ));

        // Act

        Flux<MaxStockProductResponse> result =
                getMaxStockProductsUseCase.execute(1L);

        // Assert

        StepVerifier.create(result)

                .assertNext(response -> {
                    assertEquals(
                            new MaxStockProductResponse(
                                    1L,
                                    "Sucursal Centro",
                                    2L,
                                    "Producto B",
                                    100
                            ),
                            response
                    );
                })

                .verifyComplete();

        verify(franchiseRepository)
                .findById(1L);

        verify(branchRepository)
                .findByFranchiseId(1L);

        verify(productRepository)
                .findByBranchId(1L);
    }


    @Test
    void shouldReturnEmptyFluxWhenAllBranchesHaveNoProducts() {

        // Arrange

        Branch branch1 = new Branch();
        branch1.setId(1L);
        branch1.setName("Sucursal Centro");

        Branch branch2 = new Branch();
        branch2.setId(2L);
        branch2.setName("Sucursal Norte");

        Franchise franchise = new Franchise();
        franchise.setId(1L);
        franchise.setName("Franquicia Test");

        when(franchiseRepository.findById(1L))
                .thenReturn(Mono.just(franchise));

        when(branchRepository.findByFranchiseId(1L))
                .thenReturn(Flux.just(
                        branch1,
                        branch2
                ));

        when(productRepository.findByBranchId(1L))
                .thenReturn(Flux.empty());

        when(productRepository.findByBranchId(2L))
                .thenReturn(Flux.empty());

        // Act

        Flux<MaxStockProductResponse> result =
                getMaxStockProductsUseCase.execute(1L);

        // Assert

        StepVerifier.create(result)
                .verifyComplete();

        verify(franchiseRepository)
                .findById(1L);

        verify(branchRepository)
                .findByFranchiseId(1L);

        verify(productRepository)
                .findByBranchId(1L);

        verify(productRepository)
                .findByBranchId(2L);
    }
}