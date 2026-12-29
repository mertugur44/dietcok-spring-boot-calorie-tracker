package com.calorie.tracker.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.calorie.tracker.entity.Consumption;
import com.calorie.tracker.entity.Food;
import com.calorie.tracker.entity.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ConsumptionRepository extends JpaRepository<Consumption, Long> {
    @EntityGraph(attributePaths = "food")
    List<Consumption> findByUserAndDate(User user, LocalDate date);

    @EntityGraph(attributePaths = "food")
    List<Consumption> findByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate);

    @EntityGraph(attributePaths = {"food", "user"})
    Optional<Consumption> findWithFoodAndUserById(Long id);

    boolean existsByFood(Food food);
}
