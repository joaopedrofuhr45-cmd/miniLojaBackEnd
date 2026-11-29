package com.miniloja.category;

import com.miniloja.category.dto.CategoryRequest;
import com.miniloja.category.dto.CategoryResponse;
import com.miniloja.common.exception.ConflictException;
import com.miniloja.common.exception.NotFoundException;
import com.miniloja.product.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> list() {
        return categoryRepository.findAllWithProductCount();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest req) {
        String name = req.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Já existe uma categoria com esse nome");
        }
        Category saved = categoryRepository.save(new Category(name));
        return new CategoryResponse(saved.getId(), saved.getName(), 0L);
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest req) {
        Category category = find(id);
        String name = req.name().trim();
        categoryRepository.findByNameIgnoreCase(name)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ConflictException("Já existe uma categoria com esse nome");
                });
        category.setName(name);
        categoryRepository.flush();
        return categoryRepository.findWithProductCount(id).orElseThrow();
    }

    @Transactional
    public void delete(Long id) {
        Category category = find(id);
        // conta também produtos inativos: a FK impediria apagar de qualquer jeito
        if (productRepository.existsByCategoryId(id)) {
            throw new ConflictException("Categoria possui produtos; mova ou remova antes de excluir");
        }
        categoryRepository.delete(category);
    }

    private Category find(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));
    }
}
