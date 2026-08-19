package com.franchise.franchise_api.infrastructure.config;

import com.franchise.franchise_api.application.usecase.CreateBranchUseCase;
import com.franchise.franchise_api.application.usecase.CreateFranchiseUseCase;
import com.franchise.franchise_api.application.usecase.CreateProductUseCase;
import com.franchise.franchise_api.application.usecase.DeleteProductUseCase;
import com.franchise.franchise_api.domain.repository.FranchiseRepository;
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
            FranchiseRepository franchiseRepository) {

        return new CreateBranchUseCase(franchiseRepository);
    }
    @Bean
    public CreateProductUseCase createProductUseCase(
            FranchiseRepository franchiseRepository) {

        return new CreateProductUseCase(franchiseRepository);
    }

    @Bean
    public DeleteProductUseCase deleteProductUseCase(
            FranchiseRepository franchiseRepository) {

        return new DeleteProductUseCase(franchiseRepository);
    }
}
