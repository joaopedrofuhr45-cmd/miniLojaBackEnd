package com.miniloja.modules.store;

import java.math.BigDecimal;

/** Bate com {@code StoreInfo} do front. */
public record StoreInfoResponse(
        BigDecimal freeShippingThreshold,
        BigDecimal shippingFee,
        int maxInstallments,
        int returnDays
) {
}
