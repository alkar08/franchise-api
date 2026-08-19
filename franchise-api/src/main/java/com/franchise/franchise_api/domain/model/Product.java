package com.franchise.franchise_api.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    private Long id;
    private String name;
    private Integer stock;


    public void updateStock(Integer stock) {

        if (stock == null || stock < 0) {
            throw new IllegalArgumentException(
                    "Stock cannot be negative"
            );
        }

        this.stock = stock;
    }
}
