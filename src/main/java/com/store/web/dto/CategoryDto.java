package com.store.web.dto;

public record CategoryDto(
        Long id,
        String name,
        long productCount,
        long totalStockValue
) {
}
