package com.miniloja.modules.product;

import com.miniloja.modules.category.CategoryRepository;
import com.miniloja.modules.category.dto.CategoryResponse;
import com.miniloja.modules.product.domain.Product;
import com.miniloja.modules.product.domain.ProductRepository;
import com.miniloja.modules.product.domain.ProductSpecs;
import com.miniloja.modules.product.dto.ProductResponse;
import com.miniloja.modules.product.dto.ShowcaseResponse;
import com.miniloja.modules.product.dto.ShowcaseResponse.Section;
import com.miniloja.modules.product.mapper.ProductMapper;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Monta a vitrine da home. O número de seções acompanha o número de produtos com estoque
 * ({@code ceil(total / PRODUCTS_PER_SECTION)}, entre 1 e {@link #MAX_SECTIONS}); só entram seções que
 * conseguem mostrar pelo menos {@link #GRID_SIZE} produtos. A cada {@link #CAROUSEL_EVERY} seções, uma vira carrossel.
 */
@Service
@RequiredArgsConstructor
public class ShowcaseService {

    public static final int MAX_SECTIONS = 15;
    static final int PRODUCTS_PER_SECTION = 5;
    static final int GRID_SIZE = 4;
    static final int CAROUSEL_SIZE = 12;
    static final int CAROUSEL_MIN = 6;
    static final int CAROUSEL_EVERY = 3;
    private static final BigDecimal CHEAP_LIMIT = new BigDecimal("100");
    private static final BigDecimal PREMIUM_FROM = new BigDecimal("200");
    private static final int LOW_STOCK = 5;

    /** A vitrine faz ~10 queries; como a home é a página mais acessada, guardamos o resultado por alguns segundos. */
    static final long CACHE_TTL_NANOS = TimeUnit.SECONDS.toNanos(30);

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    private record Cached(long takenAt, ShowcaseResponse value) {
    }

    private volatile Cached cached;

    /** Candidata a seção: o conteúdo só é buscado quando chega a vez dela (a lista é preguiçosa). */
    private record Candidate(String key, String title, Long categoryId, boolean onSale, BigDecimal minPrice,
                             BigDecimal maxPrice, String sort, Supplier<List<Product>> products) {
    }

    @Transactional(readOnly = true)
    public ShowcaseResponse build() {
        Cached hit = cached;
        if (hit != null && System.nanoTime() - hit.takenAt() < CACHE_TTL_NANOS) {
            return hit.value();
        }
        ShowcaseResponse fresh = compute();
        cached = new Cached(System.nanoTime(), fresh);
        return fresh;
    }

    private ShowcaseResponse compute() {
        Specification<Product> available = Specification.where(ProductSpecs.active(true)).and(ProductSpecs.inStock());
        long total = productRepository.count(available);
        if (total == 0) {
            return new ShowcaseResponse(0, List.of());
        }
        int target = (int) Math.min(MAX_SECTIONS, Math.max(1, Math.ceilDiv(total, PRODUCTS_PER_SECTION)));

        Set<Long> shown = new HashSet<>();
        List<Section> sections = new ArrayList<>();
        for (Candidate c : candidates(available)) {
            if (sections.size() >= target) {
                break;
            }
            List<Product> products = freshFirst(c.products().get(), shown);
            if (products.size() < GRID_SIZE) {
                continue;
            }
            products.forEach(p -> shown.add(p.getId()));
            sections.add(section(c, products, sections.size() + 1));
        }
        if (sections.isEmpty()) {
            // poucos produtos (< GRID_SIZE): mostra tudo numa seção só em vez de uma home vazia
            List<Product> all = fetch(available, Sort.by(Sort.Direction.DESC, "createdAt"), GRID_SIZE);
            sections.add(new Section("todos", "Nossos produtos", "grid", null, false, null, null, null,
                    all.stream().map(productMapper::toResponse).toList()));
        }
        return new ShowcaseResponse(total, sections);
    }

    /** Ordem de prioridade das seções: destaques, uma por categoria (as maiores primeiro) e faixas de preço/estoque. */
    private List<Candidate> candidates(Specification<Product> available) {
        List<Candidate> out = new ArrayList<>();
        out.add(new Candidate("ofertas", "Ofertas da semana", null, true, null, null, null, () ->
                fetch(available.and(ProductSpecs.onSale()), Sort.by(Sort.Direction.DESC, "createdAt"), 40).stream()
                        .sorted(Comparator.comparing((Product p) -> p.discountPercent() == null ? 0 : p.discountPercent()).reversed())
                        .limit(CAROUSEL_SIZE).toList()));
        out.add(new Candidate("lancamentos", "Lançamentos", null, false, null, null, "newest", () ->
                fetch(available, Sort.by(Sort.Direction.DESC, "createdAt"), CAROUSEL_SIZE)));
        out.add(new Candidate("mais-vendidos", "Mais vendidos", null, false, null, null, null, this::bestSellers));

        // uma seção por categoria, das mais cheias pras mais vazias (empate: ordem alfabética)
        categoryRepository.findAllWithProductCount().stream()
                .sorted(Comparator.comparingLong(CategoryResponse::productCount).reversed()
                        .thenComparing(CategoryResponse::name))
                .forEach(cat -> out.add(new Candidate("categoria-" + cat.id(), cat.name(), cat.id(), false, null, null, null, () ->
                        fetch(available.and(ProductSpecs.category(cat.id())),
                                Sort.by(Sort.Direction.DESC, "createdAt"), CAROUSEL_SIZE))));

        out.add(new Candidate("ate-100", "Até R$ 100", null, false, null, CHEAP_LIMIT, "price_asc", () ->
                fetch(available.and(ProductSpecs.maxPrice(CHEAP_LIMIT)), Sort.by(Sort.Direction.ASC, "price"), CAROUSEL_SIZE)));
        out.add(new Candidate("premium", "Peças premium", null, false, PREMIUM_FROM, null, "price_desc", () ->
                fetch(available.and(ProductSpecs.minPrice(PREMIUM_FROM)), Sort.by(Sort.Direction.DESC, "price"), CAROUSEL_SIZE)));
        out.add(new Candidate("ultimas-unidades", "Últimas unidades", null, false, null, null, null, () ->
                fetch(available.and(ProductSpecs.lowStock(LOW_STOCK)), Sort.by(Sort.Direction.ASC, "stock"), CAROUSEL_SIZE)));
        return out;
    }

    private Section section(Candidate c, List<Product> products, int position) {
        boolean carousel = position % CAROUSEL_EVERY == 0 && products.size() >= CAROUSEL_MIN;
        List<Product> shownProducts = carousel ? products : products.subList(0, GRID_SIZE);
        List<ProductResponse> dto = shownProducts.stream().map(productMapper::toResponse).toList();
        return new Section(c.key(), c.title(), carousel ? "carousel" : "grid", c.categoryId(), c.onSale(),
                c.minPrice(), c.maxPrice(), c.sort(), dto);
    }

    /** Produtos que ainda não apareceram em outra seção vêm primeiro; os repetidos só completam o mínimo. */
    private static List<Product> freshFirst(List<Product> products, Set<Long> shown) {
        List<Product> fresh = products.stream().filter(p -> !shown.contains(p.getId())).toList();
        if (fresh.size() >= GRID_SIZE) {
            return fresh;
        }
        List<Product> out = new ArrayList<>(fresh);
        products.stream().filter(p -> shown.contains(p.getId())).forEach(out::add);
        return out;
    }

    private List<Product> bestSellers() {
        List<Long> ids = productRepository.findBestSellerIds(PageRequest.of(0, CAROUSEL_SIZE));
        if (ids.isEmpty()) {
            return List.of();
        }
        Map<Long, Product> byId = new LinkedHashMap<>();
        productRepository.findByIdIn(ids).forEach(p -> byId.put(p.getId(), p));
        return ids.stream().map(byId::get).filter(p -> p != null).toList();
    }

    private List<Product> fetch(Specification<Product> spec, Sort sort, int size) {
        return productRepository.findAll(spec, PageRequest.of(0, size, sort.and(Sort.by("id")))).getContent();
    }
}
