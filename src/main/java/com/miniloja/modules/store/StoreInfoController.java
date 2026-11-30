package com.miniloja.modules.store;

import com.miniloja.modules.store.mapper.StoreInfoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/store-info")
@RequiredArgsConstructor
public class StoreInfoController {

    private final StoreProperties properties;
    private final StoreInfoMapper mapper;

    @GetMapping
    public ResponseEntity<StoreInfoResponse> get() {
        return ResponseEntity.ok(mapper.toResponse(properties));
    }
}
