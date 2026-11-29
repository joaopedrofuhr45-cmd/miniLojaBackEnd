package com.miniloja.product;

import com.miniloja.category.Category;
import com.miniloja.category.CategoryRepository;
import com.miniloja.common.Pagination;
import com.miniloja.common.dto.PageResponse;
import com.miniloja.common.exception.BusinessException;
import com.miniloja.common.exception.NotFoundException;
import com.miniloja.product.dto.ProductRequest;
import com.miniloja.product.dto.ProductResponse;
import java.math.BigDecimal;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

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
        return PageResponse.from(result.map(ProductResponse::from));
    }

    @Transactional(readOnly = true)
    public ProductResponse getActive(Long id) {
        return productRepository.findByIdAndActiveTrue(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado"));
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
        return PageResponse.from(result.map(ProductResponse::from));
    }

    @Transactional(readOnly = true)
    public ProductResponse adminGet(Long id) {
        return ProductResponse.from(findOrThrow(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest req) {
        validatePrices(req);
        Product product = new Product(req.name().trim(), req.description(), req.price(), req.originalPrice(),
                req.stock(), req.imageUrl(), findCategory(req.categoryId()));
        if (req.active() != null) {
            product.setActive(req.active());
        }
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest req) {
        validatePrices(req);
        Product product = findOrThrow(id);
        product.setName(req.name().trim());
        product.setDescription(req.description());
        product.setPrice(req.price());
        product.setOriginalPrice(req.originalPrice());
        product.setStock(req.stock());
        product.setImageUrl(req.imageUrl());
        product.setCategory(findCategory(req.categoryId()));
        if (req.active() != null) {
            product.setActive(req.active());
        }
        return ProductResponse.from(product);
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
