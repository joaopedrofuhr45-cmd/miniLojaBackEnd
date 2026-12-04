package com.miniloja.modules.product.domain;

import com.miniloja.modules.order.domain.OrderItem;
import com.miniloja.modules.order.domain.OrderStatus;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.math.BigDecimal;
import org.springframework.data.jpa.domain.Specification;

/** Filtros dinâmicos do catálogo. Cada método retorna "sem filtro" (conjunction) quando o valor é null. */
public final class ProductSpecs {

    private ProductSpecs() {
    }

    /**
     * Ordena por unidades vendidas (soma de order_items, ignorando pedidos cancelados), maior primeiro.
     * Empate (ou nenhuma venda ainda) desempata por id, para a ordem ser estável. Não filtra nada.
     * Na query de contagem (paginação) não ordena.
     */
    public static Specification<Product> orderByBestSellers() {
        return (root, query, cb) -> {
            if (query != null && query.getResultType() != Long.class && query.getResultType() != long.class) {
                Subquery<Integer> sold = query.subquery(Integer.class);
                Root<OrderItem> item = sold.from(OrderItem.class);
                sold.select(cb.coalesce(cb.sum(item.<Integer>get("quantity")), 0))
                        .where(cb.equal(item.get("product"), root),
                                cb.notEqual(item.get("order").get("status"), OrderStatus.CANCELED));
                query.orderBy(cb.desc(sold), cb.asc(root.get("id")));
            }
            return cb.conjunction();
        };
    }

    public static Specification<Product> active(boolean value) {
        return (root, q, cb) -> cb.equal(root.get("active"), value);
    }

    public static Specification<Product> search(String term) {
        if (term == null || term.isBlank()) {
            return (root, q, cb) -> cb.conjunction();
        }
        String like = "%" + escape(term.trim().toLowerCase()) + "%";
        return (root, q, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), like, '\\'),
                cb.like(cb.lower(cb.coalesce(root.<String>get("description"), "")), like, '\\'));
    }

    public static Specification<Product> category(Long categoryId) {
        if (categoryId == null) {
            return (root, q, cb) -> cb.conjunction();
        }
        return (root, q, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Product> minPrice(BigDecimal min) {
        if (min == null) {
            return (root, q, cb) -> cb.conjunction();
        }
        return (root, q, cb) -> cb.greaterThanOrEqualTo(root.<BigDecimal>get("price"), min);
    }

    public static Specification<Product> maxPrice(BigDecimal max) {
        if (max == null) {
            return (root, q, cb) -> cb.conjunction();
        }
        return (root, q, cb) -> cb.lessThanOrEqualTo(root.<BigDecimal>get("price"), max);
    }

    public static Specification<Product> onSale() {
        return (root, q, cb) -> cb.and(
                cb.isNotNull(root.get("originalPrice")),
                cb.greaterThan(root.<BigDecimal>get("originalPrice"), root.<BigDecimal>get("price")));
    }

    public static Specification<Product> outOfStock() {
        return (root, q, cb) -> cb.lessThanOrEqualTo(root.<Integer>get("stock"), 0);
    }

    /** Escapa % e _ para o usuário não injetar curingas no LIKE. */
    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
