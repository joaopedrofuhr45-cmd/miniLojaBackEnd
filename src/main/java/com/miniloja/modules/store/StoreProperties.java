package com.miniloja.modules.store;

import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Regras públicas da loja (application.yml → {@code app.store}). */
@ConfigurationProperties("app.store")
public record StoreProperties(
        BigDecimal shippingFee,
        BigDecimal freeShippingThreshold,
        int maxInstallments,
        @DefaultValue("7") int returnDays
) {
}
