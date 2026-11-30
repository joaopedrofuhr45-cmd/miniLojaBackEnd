package com.miniloja.modules.product.dto;

import java.math.BigDecimal;

/** Bate com {@code Product} do front. {@code discountPercent} e {@code originalPrice} são null sem promoção. */
public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        BigDecimal originalPrice,
        Integer discountPercent,
        int stock,
        String imageUrl,
        boolean active,
        CategoryRef category
) {

    public record CategoryRef(Long id, String name) {
    }
}
