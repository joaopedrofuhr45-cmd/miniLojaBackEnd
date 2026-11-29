package com.miniloja.common.model;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

/**
 * Endereço. Embutido em {@code orders} (endereço de entrega, congelado no pedido)
 * e em {@code users} (último endereço usado, pré-preenche o checkout).
 */
@Embeddable
@Getter
@Setter
public class Address {

    private String zipCode;
    private String street;
    private String number;
    private String complement;
    private String district;
    private String city;
    private String state;

    protected Address() {
    }

    public Address(String zipCode, String street, String number, String complement,
                   String district, String city, String state) {
        this.zipCode = zipCode;
        this.street = street;
        this.number = number;
        this.complement = complement;
        this.district = district;
        this.city = city;
        this.state = state;
    }
}
