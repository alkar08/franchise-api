package com.franchise.franchise_api.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Branch {
    private Long id;
    private String name;
    private Long franchiseId;
    private List<Product> products = new ArrayList<>();

    public void addProduct(Product product){
        this.products.add(product);
    }
    public void removeProduct(Long productId) {

        boolean removed = this.products.removeIf(product ->
                product.getId().equals(productId));

        if (!removed) {
            throw new IllegalArgumentException("Product not found");
        }
    }
}
