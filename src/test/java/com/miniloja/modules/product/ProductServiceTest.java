package com.miniloja.modules.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.miniloja.modules.category.Category;
import com.miniloja.modules.category.CategoryRepository;
import com.miniloja.modules.product.domain.Product;
import com.miniloja.modules.product.domain.ProductRepository;
import com.miniloja.modules.product.dto.ProductRequest;
import com.miniloja.modules.product.dto.ProductResponse;
import com.miniloja.modules.product.mapper.ProductMapper;
import com.miniloja.shared.exception.BusinessException;
import com.miniloja.shared.exception.ConflictException;
import com.miniloja.shared.exception.NotFoundException;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock ProductRepository productRepository;
    @Mock CategoryRepository categoryRepository;

    ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(productRepository, categoryRepository, new ProductMapper());
    }

    @Test
    void precoOriginalMenorOuIgualAoPrecoEhRecusado() {
        assertThatThrownBy(() -> service.create(request("50.00", "50.00")))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> service.create(request("50.00", "40.00")))
                .isInstanceOf(BusinessException.class);
        verify(productRepository, never()).save(any());
    }

    @Test
    void criaProdutoEmPromocaoComDescontoArredondado() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(new Category("Cat")));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductResponse r = service.create(request("49.90", "59.90"));

        assertThat(r.originalPrice()).isEqualByComparingTo("59.90");
        assertThat(r.discountPercent()).isEqualTo(17);     // (59,90 - 49,90) / 59,90 = 16,7%
        assertThat(r.active()).isTrue();
    }

    @Test
    void semPromocaoNaoTemDesconto() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(new Category("Cat")));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductResponse r = service.create(request("49.90", null));

        assertThat(r.originalPrice()).isNull();
        assertThat(r.discountPercent()).isNull();
    }

    @Test
    void categoriaInexistenteEhRecusada() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request("10.00", null))).isInstanceOf(BusinessException.class);
    }

    @Test
    void deleteEhSoftDelete() {
        Product p = new Product("P", null, new BigDecimal("10.00"), null, 5, null, new Category("Cat"));
        when(productRepository.findWithCategoryById(7L)).thenReturn(Optional.of(p));

        service.delete(7L);

        assertThat(p.isActive()).isFalse();
        verify(productRepository, never()).delete(any(Product.class));
    }

    @Test
    void produtoInativoNaoApareceNoCatalogoPublico() {
        when(productRepository.findByIdAndActiveTrue(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getActive(7L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void statusInvalidoNoAdminEh422() {
        assertThatThrownBy(() -> service.adminSearch(null, null, "xyz", 0, 10))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void ordenacaoAceitaOsValoresDoFront() {
        assertThat(ProductService.toSort("price_asc"))
                .isEqualTo(Sort.by(Sort.Direction.ASC, "price").and(Sort.by("id")));
        assertThat(ProductService.toSort("price_desc").getOrderFor("price").getDirection())
                .isEqualTo(Sort.Direction.DESC);
        assertThat(ProductService.toSort("newest").getOrderFor("createdAt")).isNotNull();
        assertThat(ProductService.toSort("qualquer-coisa").getOrderFor("createdAt")).isNotNull();
    }

    @Test
    void editarComEstoqueDesatualizadoEhConflito() {
        Product p = new Product("P", null, new BigDecimal("10.00"), null, 9, null, new Category("Cat"));
        when(productRepository.findWithCategoryById(7L)).thenReturn(Optional.of(p));
        ProductRequest stale = new ProductRequest("P", null, new BigDecimal("10.00"), null, 10, null, 1L, null, 10);

        assertThatThrownBy(() -> service.update(7L, stale)).isInstanceOf(ConflictException.class);
        assertThat(p.getStock()).isEqualTo(9);
    }

    private ProductRequest request(String price, String originalPrice) {
        return new ProductRequest("Produto", "desc", new BigDecimal(price),
                originalPrice == null ? null : new BigDecimal(originalPrice), 10, null, 1L, null, null);
    }
}
