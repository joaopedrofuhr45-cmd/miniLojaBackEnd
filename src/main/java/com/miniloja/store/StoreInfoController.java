package com.miniloja.store;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/store-info")
@RequiredArgsConstructor
public class StoreInfoController {

    private final StoreProperties properties;

    @GetMapping
    public StoreInfoResponse get() {
        return StoreInfoResponse.from(properties);
    }
}
