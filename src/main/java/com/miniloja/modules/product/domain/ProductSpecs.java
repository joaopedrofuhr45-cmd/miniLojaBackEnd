package com.miniloja.modules.product.domain;

import java.math.BigDecimal;
import org.springframework.data.jpa.domain.Specification;

/** Filtros dinâmicos do catálogo. Cada método retorna "sem filtro" (conjunction) quando o valor é null. */
public final class ProductSpecs {

    private ProductSpecs() {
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

    /** Só o que dá pra comprar agora (vitrines não mostram produto esgotado). */
    public static Specification<Product> inStock() {
        return (root, q, cb) -> cb.greaterThan(root.<Integer>get("stock"), 0);
    }

    public static Specification<Product> lowStock(int max) {
        return (root, q, cb) -> cb.and(
                cb.greaterThan(root.<Integer>get("stock"), 0),
                cb.lessThanOrEqualTo(root.<Integer>get("stock"), max));
    }

    public static Specification<Product> outOfStock() {
        return (root, q, cb) -> cb.lessThanOrEqualTo(root.<Integer>get("stock"), 0);
    }

    /** Escapa % e _ para o usuário não injetar curingas no LIKE. */
    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
