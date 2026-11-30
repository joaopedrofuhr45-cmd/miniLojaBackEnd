package com.miniloja.modules.store.mapper;

import com.miniloja.modules.store.StoreInfoResponse;
import com.miniloja.modules.store.StoreProperties;
import org.springframework.stereotype.Component;

@Component
public class StoreInfoMapper {

    public StoreInfoResponse toResponse(StoreProperties p) {
        return new StoreInfoResponse(p.freeShippingThreshold(), p.shippingFee(), p.maxInstallments(), p.returnDays());
    }
}
