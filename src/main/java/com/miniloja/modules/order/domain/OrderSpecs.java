package com.miniloja.modules.order.domain;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class OrderSpecs {

    private OrderSpecs() {
    }

    public static Specification<Order> ofUser(Long userId) {
        return (root, q, cb) -> cb.equal(root.get("user").get("id"), userId);
    }

    public static Specification<Order> withStatus(OrderStatus status) {
        if (status == null) {
            return (root, q, cb) -> cb.conjunction();
        }
        return (root, q, cb) -> cb.equal(root.get("status"), status);
    }

    /** Busca do admin: nº do pedido ("42" ou "#42"), nome ou e-mail do cliente. */
    public static Specification<Order> search(String term) {
        if (term == null || term.isBlank()) {
            return (root, q, cb) -> cb.conjunction();
        }
        String cleaned = term.trim();
        String digits = cleaned.startsWith("#") ? cleaned.substring(1) : cleaned;
        String like = "%" + cleaned.toLowerCase().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";

        return (root, q, cb) -> {
            var user = root.join("user", JoinType.INNER);
            List<Predicate> any = new ArrayList<>();
            any.add(cb.like(cb.lower(user.<String>get("name")), like, '\\'));
            any.add(cb.like(cb.lower(user.<String>get("email")), like, '\\'));
            if (digits.matches("\\d{1,18}")) {
                any.add(cb.equal(root.get("id"), Long.parseLong(digits)));
            }
            return cb.or(any.toArray(new Predicate[0]));
        };
    }
}
