package com.miniloja.product.dto;

import com.miniloja.product.domain.Product;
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

    public static ProductResponse from(Product p) {
        return new ProductResponse(
                p.getId(), p.getName(), p.getDescription(), p.getPrice(),
                p.isOnSale() ? p.getOriginalPrice() : null,
                p.discountPercent(),
                p.getStock(), p.getImageUrl(), p.isActive(),
                new CategoryRef(p.getCategory().getId(), p.getCategory().getName()));
    }
}
