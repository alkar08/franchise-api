package com.franchise.franchise_api.application.dto;

public record MaxStockProductResponse(Long branchId,
                                      String branchName,
                                      Long productId,
                                      String productName,
                                      Integer stock) {
}
