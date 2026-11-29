package com.miniloja.common.mapper;

import com.miniloja.common.Address;
import com.miniloja.common.dto.AddressDto;
import org.springframework.stereotype.Component;

@Component
public class AddressMapper {

    public Address toEntity(AddressDto dto) {
        return new Address(dto.cep(), dto.street(), dto.number(), dto.complement(),
                dto.district(), dto.city(), dto.state().toUpperCase());
    }

    /** Null se não há endereço salvo (o usuário nunca informou um). */
    public AddressDto toDto(Address a) {
        if (a == null || a.getStreet() == null) {
            return null;
        }
        return new AddressDto(a.getZipCode(), a.getStreet(), a.getNumber(), a.getComplement(),
                a.getDistrict(), a.getCity(), a.getState());
    }
}
