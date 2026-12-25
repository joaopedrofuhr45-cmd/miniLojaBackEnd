package com.miniloja.modules.product;

import com.miniloja.modules.category.Category;
import com.miniloja.modules.category.CategoryRepository;
import com.miniloja.modules.product.domain.Product;
import com.miniloja.modules.product.domain.ProductRepository;
import com.miniloja.modules.product.domain.ProductSpecs;
import com.miniloja.modules.product.domain.RelatedProducts;
import com.miniloja.modules.product.dto.ProductRequest;
import com.miniloja.modules.product.dto.ProductResponse;
import com.miniloja.modules.product.mapper.ProductMapper;
import com.miniloja.shared.exception.BusinessException;
import com.miniloja.shared.exception.ConflictException;
import com.miniloja.shared.exception.NotFoundException;
import com.miniloja.shared.web.PageResponse;
import com.miniloja.shared.web.Pagination;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    // ---------- catálogo público (só produtos ativos) ----------

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(String search, Long categoryId, BigDecimal minPrice,
                                                BigDecimal maxPrice, boolean onSale, String sort,
                                                int page, int size) {
        Specification<Product> spec = Specification.where(ProductSpecs.active(true))
                .and(ProductSpecs.search(search))
                .and(ProductSpecs.category(categoryId))
                .and(ProductSpecs.minPrice(minPrice))
                .and(ProductSpecs.maxPrice(maxPrice));
        if (onSale) {
            spec = spec.and(ProductSpecs.onSale());
        }
        Page<Product> result = productRepository.findAll(spec, Pagination.of(page, size, toSort(sort)));
        return PageResponse.from(result.map(productMapper::toResponse));
    }

    /** Dados dos nove produtos do banner, buscados em uma consulta curta e separada da vitrine completa. */
    @Transactional(readOnly = true)
    public List<ProductResponse> banner() {
        return productRepository.findBannerProducts(PageRequest.of(0, 9,
                        Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"))))
                .stream().map(productMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getActive(Long id) {
        return productRepository.findByIdAndActiveTrue(id)
                .map(productMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado"));
    }

    private static final int RELATED_DEFAULT = 8;
    private static final int RELATED_MAX = 12;
    private static final int RELATED_CANDIDATES = 60;

    /**
     * Produtos relacionados ao {@code id} (mesmo tipo de peça ou mesma categoria, ranqueados por semelhança).
     * Sem parente no banco → lista vazia: o front não mostra a seção em vez de sugerir coisa sem relação.
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> related(Long id, int limit) {
        Product base = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado"));
        int safeLimit = limit <= 0 ? RELATED_DEFAULT : Math.min(limit, RELATED_MAX);
        List<Product> candidates = productRepository.findRelatedCandidates(
                base.getId(), base.getCategory().getId(), RelatedProducts.queryPrefix(base.getName()),
                PageRequest.of(0, RELATED_CANDIDATES, Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by("id"))));
        return RelatedProducts.rank(base, candidates, safeLimit).stream().map(productMapper::toResponse).toList();
    }

    // ---------- admin ----------

    /** @param status {@code active | inactive | out} (sem estoque); null = todos */
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> adminSearch(String search, Long categoryId, String status,
                                                     int page, int size) {
        Specification<Product> spec = Specification.where(ProductSpecs.search(search))
                .and(ProductSpecs.category(categoryId));
        if (status != null && !status.isBlank()) {
            spec = spec.and(switch (status.toLowerCase(Locale.ROOT)) {
                case "active" -> ProductSpecs.active(true);
                case "inactive" -> ProductSpecs.active(false);
                case "out" -> ProductSpecs.outOfStock();
                default -> throw new BusinessException("Status inválido: use active, inactive ou out");
            });
        }
        Page<Product> result = productRepository.findAll(spec,
                Pagination.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by("id"))));
        return PageResponse.from(result.map(productMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ProductResponse adminGet(Long id) {
        return productMapper.toResponse(findOrThrow(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest req) {
        validatePrices(req);
        Product product = productMapper.toEntity(req, findCategory(req.categoryId()));
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest req) {
        validatePrices(req);
        productRepository.lockById(id);
        Product product = findOrThrow(id);
        if (req.previousStock() != null && req.previousStock() != product.getStock()) {
            throw new ConflictException("O estoque mudou enquanto você editava. Recarregue a página.");
        }
        productMapper.updateEntity(product, req, findCategory(req.categoryId()));
        return productMapper.toResponse(product);
    }

    /** Soft delete: pedidos antigos continuam apontando para o produto. */
    @Transactional
    public void delete(Long id) {
        findOrThrow(id).setActive(false);
    }

    // ---------- helpers ----------

    private Product findOrThrow(Long id) {
        return productRepository.findWithCategoryById(id)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado"));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Categoria não encontrada"));
    }

    private void validatePrices(ProductRequest req) {
        if (req.originalPrice() != null && req.originalPrice().compareTo(req.price()) <= 0) {
            throw new BusinessException("O preço original deve ser maior que o preço atual (ou deixe em branco)");
        }
    }

    /** Aceita {@code price_asc}, {@code price_desc}, {@code newest}; qualquer outro valor = relevance. */
    static Sort toSort(String sort) {
        String key = sort == null ? "" : sort.toLowerCase(Locale.ROOT).replace("_", "").replace("-", "");
        return switch (key) {
            case "priceasc" -> Sort.by(Sort.Direction.ASC, "price").and(Sort.by("id"));
            case "pricedesc" -> Sort.by(Sort.Direction.DESC, "price").and(Sort.by("id"));
            // "relevance": ainda não existe métrica de relevância; por ora = mais recentes primeiro
            default -> Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by("id"));
        };
    }
}
