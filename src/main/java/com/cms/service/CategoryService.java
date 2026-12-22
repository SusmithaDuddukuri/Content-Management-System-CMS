package com.cms.service;

import com.cms.model.Category;
import com.cms.model.Content;
import com.cms.repository.CategoryRepository;
import com.cms.repository.ContentRepository;
import com.cms.util.SlugGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ContentRepository contentRepository;

    public CategoryService(CategoryRepository categoryRepository, ContentRepository contentRepository) {
        this.categoryRepository = categoryRepository;
        this.contentRepository = contentRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    @Transactional
    public Category create(Category category) {
        category.setSlug(SlugGenerator.toSlug(category.getName()));
        return categoryRepository.save(category);
    }

    @Transactional
    public Category update(Category category) {
        return categoryRepository.save(category);
    }

    @Transactional
    public void delete(Long id) {
        // Unlink contents that reference this category so FK does not block delete
        List<Content> linked = contentRepository.findAll().stream()
                .filter(c -> c.getCategory() != null && c.getCategory().getId().equals(id))
                .toList();
        for (Content c : linked) {
            c.setCategory(null);
            contentRepository.save(c);
        }
        categoryRepository.deleteById(id);
    }
}
