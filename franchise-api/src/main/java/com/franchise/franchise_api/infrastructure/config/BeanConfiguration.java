package com.franchise.franchise_api.infrastructure.config;

import com.franchise.franchise_api.application.usecase.*;
import com.franchise.franchise_api.domain.repository.BranchRepository;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
import com.franchise.franchise_api.domain.repository.ProductRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {
    @Bean
    public CreateFranchiseUseCase createFranchiseUseCase(
            FranchiseRepository franchiseRepository) {

        return new CreateFranchiseUseCase(franchiseRepository);
    }
    @Bean
    public CreateBranchUseCase createBranchUseCase(
            FranchiseRepository franchiseRepository,
            BranchRepository branchRepository) {

        return new CreateBranchUseCase(franchiseRepository, branchRepository);
    }
    @Bean
    public CreateProductUseCase createProductUseCase(
            FranchiseRepository franchiseRepository,
            ProductRepository productRepository,
            BranchRepository branchRepository) {

        return new CreateProductUseCase(franchiseRepository, productRepository, branchRepository);
    }

    @Bean
    public DeleteProductUseCase deleteProductUseCase(
            FranchiseRepository franchiseRepository,
            ProductRepository productRepository,
            BranchRepository branchRepository) {

        return new DeleteProductUseCase(franchiseRepository, productRepository, branchRepository);
    }
    @Bean
    public UpdateProductStockUseCase UpdateProductStockUseCase (
            FranchiseRepository franchiseRepository,
            ProductRepository productRepository,
            BranchRepository branchRepository) {

        return new UpdateProductStockUseCase(franchiseRepository, productRepository, branchRepository);
    }
    @Bean
    public GetMaxStockProductsUseCase getMaxStockProductsUseCase (
            FranchiseRepository franchiseRepository,
            BranchRepository branchRepository,
            ProductRepository productRepository)
    {

        return new GetMaxStockProductsUseCase(franchiseRepository, branchRepository, productRepository);
    }

    @Bean
    public UpdateFranchiseNameUseCase updateFranchiseNameUseCase(
            FranchiseRepository franchiseRepository) {

        return new UpdateFranchiseNameUseCase(franchiseRepository);
    }
    @Bean
    public UpdateBranchNameUseCase updateBranchNameUseCase(
            FranchiseRepository franchiseRepository,
            BranchRepository branchRepository) {

        return new UpdateBranchNameUseCase(franchiseRepository, branchRepository);
    }
    @Bean
    public UpdateProductNameUseCase updateProductNameUseCase(
            FranchiseRepository franchiseRepository,
            BranchRepository branchRepository,
            ProductRepository productRepository) {

        return new UpdateProductNameUseCase(franchiseRepository, branchRepository, productRepository);
    }



}
