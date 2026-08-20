package com.franchise.franchise_api.application.usecase;

import com.franchise.franchise_api.domain.model.Branch;
import com.franchise.franchise_api.domain.model.Franchise;
import com.franchise.franchise_api.domain.model.Product;
import com.franchise.franchise_api.domain.repository.BranchRepository;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.domain.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateProductUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CreateProductUseCase createProductUseCase;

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
        branch.setFranchiseId(franchiseId);
        branch.setProducts(new ArrayList<>());

        Product savedProduct = new Product();
        savedProduct.setName("Producto A");
        savedProduct.setStock(10);

        when(franchiseRepository.findById(franchiseId))
                .thenReturn(Mono.just(franchise));

        when(branchRepository.findByIdAndFranchiseId(
                branchId,
                franchiseId
        )).thenReturn(Mono.just(branch));

        when(productRepository.save(
                eq(branchId),
                any(Product.class)
        )).thenReturn(Mono.just(savedProduct));

        // Act
        Mono<Product> result =
                createProductUseCase.execute(
                        franchiseId,
                        branchId,
                        "Producto A",
                        10
                );

        // Assert
        StepVerifier.create(result)
                .assertNext(product -> {

                    assertEquals(
                            "Producto A",
                            product.getName()
                    );

                    assertEquals(
                            10,
                            product.getStock()
                    );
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
                .save(
                        eq(branchId),
                        any(Product.class)
                );
    }
}