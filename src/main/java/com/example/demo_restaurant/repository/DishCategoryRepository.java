package com.example.demo_restaurant.repository;

import com.example.demo_restaurant.model.DishCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DishCategoryRepository extends JpaRepository<DishCategory, Long> {
    Boolean existsByName(String name);
    DishCategory getCategoryById(Long id);
}
