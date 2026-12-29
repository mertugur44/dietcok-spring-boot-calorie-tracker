package com.calorie.tracker.service;

import com.calorie.tracker.entity.Food;
import com.calorie.tracker.entity.User;
import com.calorie.tracker.exception.InvalidInputException;
import com.calorie.tracker.exception.ResourceNotFoundException;
import com.calorie.tracker.repository.ConsumptionRepository;
import com.calorie.tracker.repository.FoodRepository;
import com.calorie.tracker.service.dto.FoodForm;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
@Tag("service")
class FoodServiceTest {

    @Mock
    private FoodRepository foodRepository;

    @Mock
    private ConsumptionRepository consumptionRepository;

    @InjectMocks
    private FoodService foodService;

    private final User user = new User("testuser", "encoded", 2000);

    @Test
    void shouldFailWhenFoodIsNotVisible() {
        when(foodRepository.findVisibleById(99L, user)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> foodService.getVisibleFood(user, 99L));
    }

    @Test
    void shouldSaveCustomFoodForOwner() {
        foodService.addCustomFood(user, form());

        ArgumentCaptor<Food> captor = ArgumentCaptor.forClass(Food.class);
        verify(foodRepository).saveAndFlush(captor.capture());
        assertEquals("Ev Böreği", captor.getValue().getName());
        assertEquals(280, captor.getValue().getCalories());
        assertEquals(8.5, captor.getValue().getProtein());
        assertEquals(user, captor.getValue().getOwner());
    }

    @Test
    void shouldRejectNameOfVisibleFood() {
        when(foodRepository.existsVisibleByName("Ev Böreği", user)).thenReturn(true);

        assertThrows(InvalidInputException.class, () -> foodService.addCustomFood(user, form()));
        verify(foodRepository, never()).saveAndFlush(any(Food.class));
    }

    @Test
    void shouldReportDuplicateOnDoubleSubmit() {
        when(foodRepository.saveAndFlush(any(Food.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThrows(InvalidInputException.class, () -> foodService.addCustomFood(user, form()));
    }

    @Test
    void shouldNotDeleteFoodUsedInRecords() {
        Food food = new Food(5L, "Ev Böreği", 280, 8.5, 30.0, 14.0);
        when(foodRepository.findByIdAndOwner(5L, user)).thenReturn(Optional.of(food));
        when(consumptionRepository.existsByFood(food)).thenReturn(true);

        assertThrows(InvalidInputException.class, () -> foodService.deleteCustomFood(user, 5L));
        verify(foodRepository, never()).delete(any(Food.class));
    }

    private FoodForm form() {
        FoodForm form = new FoodForm();
        form.setName("  Ev Böreği ");
        form.setCalories(280);
        form.setProtein(new BigDecimal("8.5"));
        form.setCarbs(new BigDecimal("30"));
        form.setFat(new BigDecimal("14"));
        return form;
    }
}
