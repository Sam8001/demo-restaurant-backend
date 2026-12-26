package com.example.demo_restaurant.service;

import com.example.demo_restaurant.dto.request.DishRequest;
import com.example.demo_restaurant.dto.response.AdminDishResponse;
import com.example.demo_restaurant.dto.response.DishResponse;
import com.example.demo_restaurant.exception.ConflictException;
import com.example.demo_restaurant.exception.ResourceNotFoundException;
import com.example.demo_restaurant.model.Dish;
import com.example.demo_restaurant.model.DishCategory;
import com.example.demo_restaurant.repository.DishCategoryRepository;
import com.example.demo_restaurant.repository.OrderItemRepository;
import org.springframework.data.domain.Sort;
import com.example.demo_restaurant.mapper.DishMapper;
import com.example.demo_restaurant.repository.DishRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DishService {

    private final DishRepository repository;

    private final DishCategoryRepository categories;
    private final OrderItemRepository orderItems;

    public DishService(DishRepository repository, DishCategoryRepository categories, OrderItemRepository orderItems) {
        this.repository = repository;
        this.categories = categories;
        this.orderItems = orderItems;
    }

    @Transactional(readOnly = true)
    public List<AdminDishResponse> getDishes() {
        return repository.findAll(Sort.by("name", "id")).stream().map(DishMapper::toAdminResponse).toList();
    }

    @Transactional
    public AdminDishResponse createDish(DishRequest request) {
        var dish = new Dish(findCategory(request.categoryId()), request.name().strip(),
                request.ingredients(), request.price());
        dish.setAvailable(request.available());
        if (request.imageUrl() != null) {
            dish.setImageUrl(request.imageUrl().isEmpty() ? null : request.imageUrl());
        }
        return DishMapper.toAdminResponse(repository.save(dish));
    }

    @Transactional
    public AdminDishResponse updateDish(Long id, DishRequest request) {
        var dish = findDish(id);
        dish.setCategory(findCategory(request.categoryId()));
        dish.setName(request.name().strip());
        dish.setIngredients(request.ingredients());
        dish.setPrice(request.price());
        dish.setAvailable(request.available());
        if (request.imageUrl() != null) {
            dish.setImageUrl(request.imageUrl().isEmpty() ? null : request.imageUrl());
        }
        return DishMapper.toAdminResponse(dish);
    }

    @Transactional
    public void deleteDish(Long id) {
        var dish = findDish(id);
        if (orderItems.existsByDishId(id)) {
            throw new ConflictException("Das Gericht ist Teil einer Bestellung. Du kannst es als nicht verfügbar markieren.");
        }
        repository.delete(dish);
    }

    private Dish findDish(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gericht wurde nicht gefunden."));
    }

    private DishCategory findCategory(Long id) {
        return categories.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategorie wurde nicht gefunden."));
    }

    @Transactional(readOnly = true)
    public List<DishResponse> getAvailableDishes() {
        return repository.findByAvailableTrue().stream()
                .map(DishMapper::toResponse)
                .toList();
    }
}