package com.miniloja.modules.category.dto;

/**
 * Bate com {@code Category} do front. {@code productCount} = produtos ATIVOS da categoria
 * (usado na sidebar: "Categoria A (8)"). Também é o alvo do construtor da query JPQL.
 */
public record CategoryResponse(Long id, String name, Long productCount) {
}
