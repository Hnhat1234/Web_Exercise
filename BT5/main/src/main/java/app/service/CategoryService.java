package app.service;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import app.model.Category;
import app.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public Page<Category> search(String name, Pageable pageable) {
        if (StringUtils.hasText(name)) {
            return categoryRepository.findByNameContainingIgnoreCase(name.trim(), pageable);
        }
        return categoryRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    @Transactional
    public Category create(String name, String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        return categoryRepository.save(category);
    }

    @Transactional
    public Category update(Long id, String name, String description) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + id));
        category.setName(name);
        category.setDescription(description);
        return category;
    }

    @Transactional
    public void delete(Long id) {
        categoryRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public boolean nameTaken(String name) {
        return categoryRepository.existsByNameIgnoreCase(name);
    }

    @Transactional(readOnly = true)
    public boolean nameTakenByOther(String name, Long id) {
        return categoryRepository.findByNameIgnoreCase(name)
                .filter(category -> !category.getId().equals(id))
                .isPresent();
    }
}
