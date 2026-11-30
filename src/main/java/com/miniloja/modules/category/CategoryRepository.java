package com.miniloja.modules.category;

import com.miniloja.modules.category.dto.CategoryResponse;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByNameIgnoreCase(String name);

    Optional<Category> findByNameIgnoreCase(String name);

    /** Todas as categorias, com a contagem de produtos ativos de cada uma (0 se não tiver). */
    @Query("""
            select new com.miniloja.modules.category.dto.CategoryResponse(c.id, c.name, count(p))
            from Category c
            left join com.miniloja.modules.product.domain.Product p on p.category = c and p.active = true
            group by c.id, c.name
            order by c.name
            """)
    List<CategoryResponse> findAllWithProductCount();

    @Query("""
            select new com.miniloja.modules.category.dto.CategoryResponse(c.id, c.name, count(p))
            from Category c
            left join com.miniloja.modules.product.domain.Product p on p.category = c and p.active = true
            where c.id = :id
            group by c.id, c.name
            """)
    Optional<CategoryResponse> findWithProductCount(@Param("id") Long id);
}
