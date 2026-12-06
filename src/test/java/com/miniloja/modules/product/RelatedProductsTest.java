package com.miniloja.modules.product;

import static org.assertj.core.api.Assertions.assertThat;

import com.miniloja.modules.category.Category;
import com.miniloja.modules.product.domain.Product;
import com.miniloja.modules.product.domain.RelatedProducts;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class RelatedProductsTest {

    private static Category cat(long id, String name) {
        Category c = new Category(name);
        ReflectionTestUtils.setField(c, "id", id);
        return c;
    }

    private static Product product(long id, String name, String price, Category category) {
        Product p = new Product(name, null, new BigDecimal(price), null, 10, null, category);
        ReflectionTestUtils.setField(p, "id", id);
        return p;
    }

    @Test
    void tipoDaPecaIgnoraAcentoECaixa() {
        assertThat(RelatedProducts.typeOf("Calça Jeans Slim")).isEqualTo("calca");
        assertThat(RelatedProducts.queryPrefix("Calça Jeans Slim")).isEqualTo("calça");
    }

    @Test
    void mesmoTipoVemAntesDeSoMesmaCategoria() {
        Category camisetas = cat(1, "Camisetas");
        Category esportivo = cat(2, "Esportivo");
        Product base = product(1, "Camiseta Preta Básica", "50.00", camisetas);
        Product mesmaCategoria = product(2, "Regata Lisa", "50.00", camisetas);
        Product mesmoTipoOutraCategoria = product(3, "Camiseta Esportiva Preta", "50.00", esportivo);

        List<Product> ranked = RelatedProducts.rank(base, List.of(mesmaCategoria, mesmoTipoOutraCategoria), 5);

        assertThat(ranked).extracting(Product::getId).containsExactly(3L, 2L);
    }

    @Test
    void semParentescoNaoSugereNada() {
        Product base = product(1, "Cinto de Couro", "80.00", cat(1, "Acessórios"));
        Product outro = product(2, "Vestido Floral", "120.00", cat(2, "Vestidos"));

        assertThat(RelatedProducts.rank(base, List.of(outro), 5)).isEmpty();
    }

    @Test
    void empateNaPontuacaoGanhaOPrecoMaisProximoELimiteEhRespeitado() {
        Category c = cat(1, "Calças");
        Product base = product(1, "Calça Jeans", "100.00", c);
        Product longe = product(2, "Calça Chino", "300.00", c);
        Product perto = product(3, "Calça Cargo", "110.00", c);
        Product base2 = product(1, "Calça Jeans", "100.00", c);

        assertThat(RelatedProducts.rank(base, List.of(longe, perto), 5)).extracting(Product::getId).containsExactly(3L, 2L);
        assertThat(RelatedProducts.rank(base2, List.of(longe, perto), 1)).hasSize(1);
    }

    @Test
    void oProprioProdutoNuncaApareceNosRelacionados() {
        Category c = cat(1, "Calças");
        Product base = product(1, "Calça Jeans", "100.00", c);

        assertThat(RelatedProducts.rank(base, List.of(base), 5)).isEmpty();
    }
}
