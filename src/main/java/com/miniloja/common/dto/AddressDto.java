package com.miniloja.common.dto;

import com.miniloja.common.model.Address;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Endereço no JSON. O front chama o CEP de {@code cep}. */
public record AddressDto(
        @NotBlank(message = "CEP é obrigatório")
        @Pattern(regexp = "\\d{5}-?\\d{3}", message = "CEP inválido")
        String cep,

        @NotBlank(message = "Rua é obrigatória")
        @Size(max = 255)
        String street,

        @NotBlank(message = "Número é obrigatório")
        @Size(max = 20)
        String number,

        @Size(max = 100)
        String complement,

        @NotBlank(message = "Bairro é obrigatório")
        @Size(max = 100)
        String district,

        @NotBlank(message = "Cidade é obrigatória")
        @Size(max = 100)
        String city,

        @NotBlank(message = "UF é obrigatória")
        @Pattern(regexp = "[A-Za-z]{2}", message = "UF deve ter 2 letras")
        String state
) {

    public Address toEmbeddable() {
        return new Address(cep, street, number, complement, district, city, state.toUpperCase());
    }

    public static AddressDto from(Address a) {
        if (a == null || a.getStreet() == null) {
            return null;
        }
        return new AddressDto(a.getZipCode(), a.getStreet(), a.getNumber(), a.getComplement(),
                a.getDistrict(), a.getCity(), a.getState());
    }
}
