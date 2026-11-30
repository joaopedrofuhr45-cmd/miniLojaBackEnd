package com.miniloja.modules.order.dto;

import com.miniloja.modules.order.domain.PaymentMethod;
import com.miniloja.shared.address.AddressDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Só ids e quantidades: preço, frete e total o servidor calcula (nunca confiar no que o cliente manda).
 */
public record CreateOrderRequest(
        @NotEmpty(message = "O pedido precisa ter ao menos um item")
        List<@Valid @NotNull ItemRequest> items,

        @NotNull(message = "Endereço é obrigatório")
        @Valid
        AddressDto address,

        @NotNull(message = "Forma de pagamento é obrigatória")
        PaymentMethod paymentMethod
) {

    public record ItemRequest(
            @NotNull(message = "Produto é obrigatório")
            Long productId,

            @Min(value = 1, message = "Quantidade mínima é 1")
            int quantity
    ) {
    }
}
