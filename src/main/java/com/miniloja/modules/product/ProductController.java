package com.miniloja.modules.product;

import com.miniloja.modules.product.dto.ProductResponse;
import com.miniloja.modules.product.dto.ShowcaseResponse;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.springframework.http.CacheControl;
import com.miniloja.shared.web.PageResponse;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ShowcaseService showcaseService;

    @GetMapping
    public ResponseEntity<PageResponse<ProductResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "false") boolean onSale,
            @RequestParam(defaultValue = "relevance") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(15, TimeUnit.SECONDS).cachePublic())
                .body(productService.search(search, category, minPrice, maxPrice, onSale, sort, page, size));
    }

    /** Vitrine da home: nº de seções proporcional ao nº de produtos (máx. 15), com carrosséis no meio. */
    @GetMapping("/showcase")
    public ResponseEntity<ShowcaseResponse> showcase() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(30, TimeUnit.SECONDS).cachePublic())
                .body(showcaseService.build());
    }

    /** Imagens do banner em uma resposta leve, independente do cálculo da vitrine completa. */
    @GetMapping("/banner")
    public ResponseEntity<List<ProductResponse>> banner() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(15, TimeUnit.SECONDS).cachePublic())
                .body(productService.banner());
    }

    /** Relacionados ao produto; lista vazia quando não há nenhum de verdade. */
    @GetMapping("/{id}/related")
    public ResponseEntity<List<ProductResponse>> related(@PathVariable Long id,
                                                         @RequestParam(defaultValue = "8") int limit) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(30, TimeUnit.SECONDS).cachePublic())
                .body(productService.related(id, limit));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(15, TimeUnit.SECONDS).cachePublic())
                .body(productService.getActive(id));
    }
}
