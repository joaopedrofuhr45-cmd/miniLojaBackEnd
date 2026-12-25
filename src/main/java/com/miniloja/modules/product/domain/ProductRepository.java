package com.miniloja.modules.product.domain;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    /** Pequena resposta independente para que o banner não espere a vitrine completa da home. */
    @EntityGraph(attributePaths = "category")
    @Query("""
            select p from Product p
            where p.active = true and p.stock > 0
              and p.imageUrl is not null and trim(p.imageUrl) <> ''
            order by p.createdAt desc, p.id desc
            """)
    List<Product> findBannerProducts(Pageable pageable);

    // category é LAZY e o DTO usa category.name → traz junto pra não fazer 1 query por produto
    @Override
    @EntityGraph(attributePaths = "category")
    Page<Product> findAll(Specification<Product> spec, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Optional<Product> findByIdAndActiveTrue(Long id);

    @EntityGraph(attributePaths = "category")
    Optional<Product> findWithCategoryById(Long id);

    /** Trava a linha até o fim da transação: uma compra não muda o estoque no meio da edição. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id")
    Optional<Product> lockById(@Param("id") Long id);

    boolean existsByCategoryId(Long categoryId);

    @EntityGraph(attributePaths = "category")
    List<Product> findByIdIn(Collection<Long> ids);

    /**
     * Candidatos a "produtos relacionados": ativos, com estoque, da mesma categoria OU do mesmo tipo
     * (primeira palavra do nome: "Camiseta", "Calça"...). O ranking fino é feito em {@code RelatedProducts}.
     * {@code typePrefix} já chega em minúsculas, só com letras (sem curingas de LIKE).
     */
    @Query("""
            select p from Product p join fetch p.category
            where p.active = true and p.stock > 0 and p.id <> :id
              and (p.category.id = :categoryId
                   or (:typePrefix <> '' and lower(p.name) like concat(:typePrefix, '%')))
            """)
    List<Product> findRelatedCandidates(@Param("id") Long id,
                                        @Param("categoryId") Long categoryId,
                                        @Param("typePrefix") String typePrefix,
                                        Pageable pageable);

    /**
     * Ids dos mais vendidos (soma das quantidades em pedidos não cancelados), do maior pro menor.
     * Usa o nome da entidade OrderItem por texto de propósito: assim o módulo product não importa o módulo order.
     */
    @Query("""
            select oi.product.id
            from OrderItem oi join oi.order o
            where o.status <> com.miniloja.modules.order.domain.OrderStatus.CANCELED
              and oi.product.active = true and oi.product.stock > 0
            group by oi.product.id
            order by sum(oi.quantity) desc, oi.product.id
            """)
    List<Long> findBestSellerIds(Pageable pageable);

    /**
     * Baixa de estoque ATÔMICA: só atualiza se ainda há quantidade suficiente (e o produto está ativo).
     * Retorna 1 se baixou, 0 se não (estoque insuficiente ou produto inativo). Duas compras simultâneas
     * do último item: só uma passa, a outra recebe 0. Sem clearAutomatically de propósito: o service
     * ainda usa entidades já carregadas depois da chamada.
     */
    @Modifying
    @Query("update Product p set p.stock = p.stock - :qty where p.id = :id and p.active = true and p.stock >= :qty")
    int decreaseStock(@Param("id") Long id, @Param("qty") int qty);

    @Modifying
    @Query("update Product p set p.stock = p.stock + :qty where p.id = :id")
    int increaseStock(@Param("id") Long id, @Param("qty") int qty);
}
