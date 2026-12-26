package com.example.demo_restaurant.service;

import com.example.demo_restaurant.dto.request.DishCategoryRequest;
import com.example.demo_restaurant.dto.response.DishCategoryResponse;
import com.example.demo_restaurant.exception.ConflictException;
import com.example.demo_restaurant.exception.ResourceNotFoundException;
import com.example.demo_restaurant.mapper.DishCategoryMapper;
import com.example.demo_restaurant.model.DishCategory;
import com.example.demo_restaurant.repository.DishCategoryRepository;
import com.example.demo_restaurant.repository.DishRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DishCategoryService {

    private final DishCategoryRepository repository;
    private final DishRepository dishRepository;

    public DishCategoryService(DishCategoryRepository repository, DishRepository dishRepository) {
        this.repository = repository;
        this.dishRepository = dishRepository;
    }

    public List<DishCategoryResponse> getAllCategories() {
        return repository.findAll().stream()
                .map(DishCategoryMapper::toResponse)
                .toList();
    }

    public DishCategoryResponse createCategory(DishCategoryRequest request) {
        String name = request.name().strip();

        if (repository.existsByName(name)) {
            throw new ConflictException("Kategorie existiert bereits");
        }

        DishCategory category = DishCategoryMapper.toEntity(new DishCategoryRequest(name, request.imageUrl()));
        applyImageUrl(category, request.imageUrl());

        return DishCategoryMapper.toResponse(repository.save(category));
    }

    @Transactional
    public DishCategoryResponse updateCategory(Long id, DishCategoryRequest request) {
        DishCategory category = findCategory(id);
        String name = request.name().strip();

        if (!name.equals(category.getName()) && repository.existsByName(name)) {
            throw new ConflictException("Kategorie existiert bereits");
        }

        category.setName(name);
        applyImageUrl(category, request.imageUrl());
        return DishCategoryMapper.toResponse(category);
    }


    public DishCategoryResponse getCategoryById(Long id) {
        return DishCategoryMapper.toResponse(findCategory(id));
    }

    private void applyImageUrl(DishCategory category, String imageUrl) {
        if (imageUrl != null) {
            category.setImageUrl(imageUrl.isEmpty() ? null : imageUrl);
        }
    }

    private DishCategory findCategory(Long id) {
        DishCategory category = repository.getCategoryById(id);
        if (category == null) {
            throw new ResourceNotFoundException("Kategorie existiert nicht");
        }
        return category;
    }

    public void deleteCategoryById(Long id) {
        DishCategory category = findCategory(id);
        if (dishRepository.existsByCategoryId(id)) {
            throw new ConflictException("Die Kategorie kann nicht gelöscht werden, solange ihr Gerichte zugeordnet sind.");
        }
        repository.delete(category);
    }

}
