package com.miniloja.modules.product;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ProductSortTest {

    @Test
    void reconheceMaisVendidosEmVariasGrafias() {
        assertThat(ProductService.isBestSellers("best_sellers")).isTrue();
        assertThat(ProductService.isBestSellers("best-sellers")).isTrue();
        assertThat(ProductService.isBestSellers("BestSellers")).isTrue();
    }

    @Test
    void outrasOrdenacoesNaoSaoMaisVendidos() {
        assertThat(ProductService.isBestSellers(null)).isFalse();
        assertThat(ProductService.isBestSellers("price_asc")).isFalse();
        assertThat(ProductService.isBestSellers("relevance")).isFalse();
    }
}
