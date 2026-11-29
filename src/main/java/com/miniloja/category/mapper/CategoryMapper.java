package com.miniloja.category.mapper;

import com.miniloja.category.Category;
import com.miniloja.category.dto.CategoryRequest;
import com.miniloja.category.dto.CategoryResponse;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public Category toEntity(CategoryRequest req) {
        return new Category(req.name().trim());
    }

    public CategoryResponse toResponse(Category c, long productCount) {
        return new CategoryResponse(c.getId(), c.getName(), productCount);
    }
}
