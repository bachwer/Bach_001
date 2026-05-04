package com._01.service.impl;

import com._01.entity.Category;
import com._01.repository.CategoryRepository;
import com._01.repository.ArtworkRepository;
import com._01.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ArtworkRepository artworkRepository;

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    @Override
    public Category saveCategory(Category category) {
        return categoryRepository.save(category);
    }

    @Override
    public void deleteCategory(Long id) {
        // Before deleting category, detach/category from artworks (set to null)
        artworkRepository.findAll().stream()
                .filter(a -> a.getCategory() != null && a.getCategory().getId().equals(id))
                .forEach(a -> {
                    a.setCategory(null);
                    artworkRepository.save(a);
                });
        categoryRepository.deleteById(id);
    }
}

