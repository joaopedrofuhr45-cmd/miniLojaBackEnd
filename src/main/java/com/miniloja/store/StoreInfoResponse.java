package com.miniloja.store;

import java.math.BigDecimal;

/** Bate com {@code StoreInfo} do front. */
public record StoreInfoResponse(
        BigDecimal freeShippingThreshold,
        BigDecimal shippingFee,
        int maxInstallments,
        int returnDays
) {

    public static StoreInfoResponse from(StoreProperties p) {
        return new StoreInfoResponse(p.freeShippingThreshold(), p.shippingFee(), p.maxInstallments(), p.returnDays());
    }
}
