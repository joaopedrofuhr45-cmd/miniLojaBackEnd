package com.miniloja.modules.product.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Vitrine da home montada pelo back: quantas seções existem depende de quantos produtos há no banco
 * (no máximo {@code ShowcaseService.MAX_SECTIONS}).
 */
public record ShowcaseResponse(long totalProducts, List<Section> sections) {

    /**
     * @param key        identificador estável da seção (serve de {@code track} no Angular)
     * @param layout     {@code grid} (4 cards em linha) ou {@code carousel} (rolagem horizontal)
     * @param categoryId/onSale/minPrice/maxPrice/sort  filtros do "Ver todas" no catálogo; tudo vazio = sem link
     */
    public record Section(
            String key,
            String title,
            String layout,
            Long categoryId,
            boolean onSale,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String sort,
            List<ProductResponse> products
    ) {
    }
}
