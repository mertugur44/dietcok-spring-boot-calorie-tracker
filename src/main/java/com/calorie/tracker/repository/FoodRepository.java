package com.calorie.tracker.repository;

import com.calorie.tracker.entity.Food;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodRepository extends JpaRepository<Food, Long> {

    List<Food> findByNameContainingIgnoreCaseOrderByName(String name);
}
