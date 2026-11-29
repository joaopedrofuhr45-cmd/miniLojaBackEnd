package com.miniloja.store;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/store-info")
public class StoreInfoController {

    private final StoreProperties properties;

    public StoreInfoController(StoreProperties properties) {
        this.properties = properties;
    }

    @GetMapping
    public StoreInfoResponse get() {
        return StoreInfoResponse.from(properties);
    }
}
