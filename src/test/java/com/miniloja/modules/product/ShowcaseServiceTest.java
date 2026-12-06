package com.miniloja.modules.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.miniloja.modules.category.CategoryRepository;
import com.miniloja.modules.category.dto.CategoryResponse;
import com.miniloja.modules.product.domain.Product;
import com.miniloja.modules.product.domain.ProductRepository;
import com.miniloja.modules.product.dto.ShowcaseResponse;
import com.miniloja.modules.product.mapper.ProductMapper;
import com.miniloja.modules.category.Category;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ShowcaseServiceTest {

    @Mock ProductRepository productRepository;
    @Mock CategoryRepository categoryRepository;

    ShowcaseService service;
    Category category;

    @BeforeEach
    void setUp() {
        service = new ShowcaseService(productRepository, categoryRepository, new ProductMapper());
        category = new Category("Camisetas");
        ReflectionTestUtils.setField(category, "id", 1L);
        lenient().when(productRepository.findBestSellerIds(any())).thenReturn(List.of());
    }

    private List<Product> products(int n) {
        List<Product> list = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            Product p = new Product("Produto " + i, null, new BigDecimal("50.00"), null, 10, null, category);
            ReflectionTestUtils.setField(p, "id", (long) i);
            list.add(p);
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    private void banco(int total, List<CategoryResponse> categorias) {
        List<Product> all = products(total);
        when(productRepository.count(any(Specification.class))).thenReturn((long) total);
        lenient().when(productRepository.findAll(any(Specification.class), any(Pageable.class))).thenAnswer(inv -> {
            Pageable pg = inv.getArgument(1);
            List<Product> slice = all.subList(0, Math.min(pg.getPageSize(), all.size()));
            return (Page<Product>) new PageImpl<>(slice);
        });
        lenient().when(categoryRepository.findAllWithProductCount()).thenReturn(categorias);
    }

    @Test
    void bancoVazioNaoGeraSecoes() {
        when(productRepository.count(any(Specification.class))).thenReturn(0L);

        ShowcaseResponse r = service.build();

        assertThat(r.sections()).isEmpty();
        assertThat(r.totalProducts()).isZero();
    }

    @Test
    void poucosProdutosViramUmaSecaoSo() {
        banco(3, List.of());

        ShowcaseResponse r = service.build();

        assertThat(r.sections()).hasSize(1);
        assertThat(r.sections().get(0).key()).isEqualTo("todos");
        assertThat(r.sections().get(0).products()).hasSize(3);
    }

    @Test
    void numeroDeSecoesNuncaPassaDeQuinze() {
        banco(300, List.of(new CategoryResponse(1L, "Camisetas", 300L)));

        ShowcaseResponse r = service.build();

        assertThat(r.sections()).isNotEmpty();
        assertThat(r.sections().size()).isLessThanOrEqualTo(ShowcaseService.MAX_SECTIONS);
    }

    @Test
    void numeroDeSecoesAcompanhaOTotalDeProdutos() {
        banco(10, List.of(new CategoryResponse(1L, "Camisetas", 10L)));

        ShowcaseResponse r = service.build();

        // ceil(10 / 5) = 2 seções, nunca mais que isso
        assertThat(r.sections().size()).isLessThanOrEqualTo(2);
    }

    @Test
    void aCadaTresSecoesUmaViraCarrosselEasOutrasSaoGridDeQuatro() {
        banco(100, List.of(new CategoryResponse(1L, "Camisetas", 100L)));

        ShowcaseResponse r = service.build();

        assertThat(r.sections().size()).isGreaterThanOrEqualTo(3);
        for (int i = 0; i < r.sections().size(); i++) {
            var s = r.sections().get(i);
            if ((i + 1) % ShowcaseService.CAROUSEL_EVERY == 0) {
                assertThat(s.layout()).isEqualTo("carousel");
                assertThat(s.products().size()).isGreaterThanOrEqualTo(ShowcaseService.CAROUSEL_MIN);
            } else {
                assertThat(s.layout()).isEqualTo("grid");
                assertThat(s.products()).hasSize(ShowcaseService.GRID_SIZE);
            }
        }
    }

    @Test
    void chamadasSeguidasReusamOCacheEmVezDeIrNoBancoDeNovo() {
        banco(10, List.of(new CategoryResponse(1L, "Camisetas", 10L)));

        ShowcaseResponse primeira = service.build();
        ShowcaseResponse segunda = service.build();

        assertThat(segunda).isSameAs(primeira);
        verify(productRepository, times(1)).count(any(Specification.class));
    }
}
