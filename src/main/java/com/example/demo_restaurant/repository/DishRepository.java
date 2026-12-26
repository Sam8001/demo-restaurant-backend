package com.example.demo_restaurant.repository;

import com.example.demo_restaurant.model.Dish;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DishRepository extends JpaRepository<Dish, Long> {
    List<Dish> findByAvailableTrue();

    List<Dish> findByCategoryId(Long categoryId);

    boolean existsByCategoryId(Long categoryId);
}
