package com.calorie.tracker.service;

import com.calorie.tracker.entity.Food;
import com.calorie.tracker.exception.ResourceNotFoundException;
import com.calorie.tracker.repository.FoodRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FoodService {

    private final FoodRepository foodRepository;

    public FoodService(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    public List<Food> getAllFoods() {
        return foodRepository.findAll();
    }

    public List<Food> searchFoods(String name) {
        return foodRepository.findByNameContainingIgnoreCaseOrderByName(name.trim());
    }

    public Food getFoodById(Long id) {
        return foodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Besin bulunamadı."));
    }
}
