package com.miniloja.modules.product.mapper;

import com.miniloja.modules.category.Category;
import com.miniloja.modules.product.domain.Product;
import com.miniloja.modules.product.dto.ProductRequest;
import com.miniloja.modules.product.dto.ProductResponse;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product p) {
        return new ProductResponse(
                p.getId(), p.getName(), p.getDescription(), p.getPrice(),
                p.isOnSale() ? p.getOriginalPrice() : null,
                p.discountPercent(),
                p.getStock(), p.getImageUrl(), p.isActive(),
                new ProductResponse.CategoryRef(p.getCategory().getId(), p.getCategory().getName()));
    }

    public Product toEntity(ProductRequest req, Category category) {
        Product product = new Product(req.name().trim(), req.description(), req.price(), req.originalPrice(),
                req.stock(), req.imageUrl(), category);
        if (req.active() != null) {
            product.setActive(req.active());
        }
        return product;
    }

    /** Aplica o PUT do admin na entidade (o {@code active} só muda se vier no request). */
    public void updateEntity(Product product, ProductRequest req, Category category) {
        product.setName(req.name().trim());
        product.setDescription(req.description());
        product.setPrice(req.price());
        product.setOriginalPrice(req.originalPrice());
        product.setStock(req.stock());
        product.setImageUrl(req.imageUrl());
        product.setCategory(category);
        if (req.active() != null) {
            product.setActive(req.active());
        }
    }
}
