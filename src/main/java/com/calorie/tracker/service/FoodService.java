package com.calorie.tracker.service;

import com.calorie.tracker.entity.Food;
import com.calorie.tracker.entity.User;
import com.calorie.tracker.exception.InvalidInputException;
import com.calorie.tracker.exception.ResourceNotFoundException;
import com.calorie.tracker.repository.ConsumptionRepository;
import com.calorie.tracker.repository.FoodRepository;
import com.calorie.tracker.service.dto.FoodForm;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FoodService {

    private static final String NAME_TAKEN = "Bu adda bir besin zaten var.";
    private static final String NOT_FOUND = "Besin bulunamadı.";

    private final FoodRepository foodRepository;
    private final ConsumptionRepository consumptionRepository;

    public FoodService(FoodRepository foodRepository, ConsumptionRepository consumptionRepository) {
        this.foodRepository = foodRepository;
        this.consumptionRepository = consumptionRepository;
    }

    public List<Food> getVisibleFoods(User user) {
        return searchFoods(user, "");
    }

    public List<Food> searchFoods(User user, String name) {
        return foodRepository.searchVisible(user, name.trim());
    }

    public Food getVisibleFood(User user, Long id) {
        return foodRepository.findVisibleById(id, user).orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
    }

    public List<Food> getCustomFoods(User user) {
        return foodRepository.findByOwnerOrderByName(user);
    }

    @Transactional
    public void addCustomFood(User user, FoodForm form) {
        if (foodRepository.existsVisibleByName(form.getName(), user)) {
            throw new InvalidInputException(NAME_TAKEN);
        }

        Food food = new Food(null, form.getName(), form.getCalories(), form.getProtein().doubleValue(),
                form.getCarbs().doubleValue(), form.getFat().doubleValue());
        food.setOwner(user);

        try {
            foodRepository.saveAndFlush(food);
        } catch (DataIntegrityViolationException ex) {
            // A double submit can add the same name after the check above.
            throw new InvalidInputException(NAME_TAKEN);
        }
    }

    @Transactional
    public void deleteCustomFood(User user, Long id) {
        Food food = foodRepository.findByIdAndOwner(id, user)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));

        if (consumptionRepository.existsByFood(food)) {
            throw new InvalidInputException("Bu besin kayıtlarınızda kullanıldığı için silinemez.");
        }

        foodRepository.delete(food);
    }
}
