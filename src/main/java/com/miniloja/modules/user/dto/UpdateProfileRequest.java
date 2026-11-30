package com.miniloja.modules.user.dto;

import com.miniloja.shared.address.AddressDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 120, message = "Nome muito longo")
        String name,

        @Valid
        AddressDto address     // opcional: null mantém o endereço atual
) {
}
