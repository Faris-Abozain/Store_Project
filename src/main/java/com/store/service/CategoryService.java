package com.store.service;

import com.store.exception.CategoryNotFoundException;
import com.store.exception.DuplicateNameException;
import com.store.exception.ResourceInUseException;
import com.store.model.Category;
import com.store.repository.CategoryRepository;
import com.store.repository.ProductRepository;
import com.store.repository.ProductRepository.CategoryStats;
import com.store.web.dto.CategoryDto;
import com.store.web.dto.CategoryRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository repository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    public List<CategoryDto> findAll() {
        Map<Long, CategoryStats> statsByCategory = new HashMap<>();
        for (CategoryStats stats : productRepository.findAllCategoryStats()) {
            statsByCategory.put(stats.getCategoryId(), stats);
        }

        List<CategoryDto> result = new ArrayList<>();
        for (Category category : repository.findAll()) {
            result.add(toDto(category, statsByCategory.get(category.getId())));
        }
        return result;
    }

    public CategoryDto findById(Long id) {
        Category category = getCategory(id);
        CategoryStats stats = productRepository.findCategoryStatsByCategoryId(id);
        return toDto(category, stats);
    }

    @Transactional
    public CategoryDto create(CategoryRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new DuplicateNameException("category", name);
        }
        Category saved = repository.save(new Category(name));
        return toDto(saved, null);
    }

    @Transactional
    public CategoryDto update(Long id, CategoryRequest request) {
        Category category = getCategory(id);
        String name = request.name().trim();
        if (!category.getName().equalsIgnoreCase(name) && repository.existsByNameIgnoreCase(name)) {
            throw new DuplicateNameException("category", name);
        }
        category.setName(name);
        Category saved = repository.save(category);
        return toDto(saved, productRepository.findCategoryStatsByCategoryId(id));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new CategoryNotFoundException(id);
        }
        if (productRepository.existsByCategoryId(id)) {
            throw new ResourceInUseException("category", id);
        }
        repository.deleteById(id);
    }

    private Category getCategory(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    private CategoryDto toDto(Category category, CategoryStats stats) {
        long productCount = stats != null ? stats.getProductCount() : 0L;
        long totalStockValue = stats != null ? stats.getTotalStockValue() : 0L;
        return new CategoryDto(category.getId(), category.getName(), productCount, totalStockValue);
    }
}
