package com.miniloja.modules.category;

import com.miniloja.modules.category.dto.CategoryRequest;
import com.miniloja.modules.category.dto.CategoryResponse;
import com.miniloja.modules.category.mapper.CategoryMapper;
import com.miniloja.modules.product.domain.ProductRepository;
import com.miniloja.shared.exception.ConflictException;
import com.miniloja.shared.exception.NotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;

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
        Category saved = categoryRepository.save(categoryMapper.toEntity(req));
        return categoryMapper.toResponse(saved, 0L);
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
