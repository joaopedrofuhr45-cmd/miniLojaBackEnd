package com.miniloja.store.mapper;

import com.miniloja.store.StoreInfoResponse;
import com.miniloja.store.StoreProperties;
import org.springframework.stereotype.Component;

@Component
public class StoreInfoMapper {

    public StoreInfoResponse toResponse(StoreProperties p) {
        return new StoreInfoResponse(p.freeShippingThreshold(), p.shippingFee(), p.maxInstallments(), p.returnDays());
    }
}
