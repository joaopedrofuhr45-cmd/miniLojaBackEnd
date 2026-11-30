package com.miniloja.modules.order.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    // user vem junto (nome do cliente no DTO); os itens vêm em lote via @BatchSize
    @Override
    @EntityGraph(attributePaths = "user")
    Page<Order> findAll(Specification<Order> spec, Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Optional<Order> findWithUserById(Long id);

    @EntityGraph(attributePaths = "user")
    Optional<Order> findByIdAndUserId(Long id, Long userId);

    @Query("select o.status as status, count(o) as total from Order o group by o.status")
    List<StatusCount> countByStatus();

    @Query("""
            select coalesce(sum(o.total), 0) from Order o
            where o.createdAt >= :from and o.status in :statuses
            """)
    BigDecimal sumTotal(@Param("from") LocalDateTime from, @Param("statuses") Collection<OrderStatus> statuses);

    interface StatusCount {
        OrderStatus getStatus();

        long getTotal();
    }
}
