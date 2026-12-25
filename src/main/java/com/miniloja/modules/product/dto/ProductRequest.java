package com.miniloja.modules.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 255, message = "Nome muito longo")
        String name,

        @Size(max = 5000, message = "Descrição muito longa")
        String description,

        @NotNull(message = "Preço é obrigatório")
        @DecimalMin(value = "0.01", message = "Preço deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "Preço inválido")
        BigDecimal price,

        @Digits(integer = 8, fraction = 2, message = "Preço original inválido")
        BigDecimal originalPrice,

        @Min(value = 0, message = "Estoque não pode ser negativo")
        int stock,

        @Size(max = 500, message = "URL da imagem muito longa")
        String imageUrl,

        @NotNull(message = "Categoria é obrigatória")
        Long categoryId,

        Boolean active,

        /** Só na edição: estoque que a tela do admin carregou. */
        Integer previousStock
) {
}
