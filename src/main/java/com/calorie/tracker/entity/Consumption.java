package com.calorie.tracker.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "consumptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Consumption {

    private static final double GRAMS_PER_AMOUNT = 100.0;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "food_id", nullable = false)
    private Food food;

    @Column(nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MealType mealType;

    @Column(nullable = false)
    private Double amount; // 1.0 represents 100 g because food values are stored per 100 g.

    public double getGrams() {
        return Math.round(amount * GRAMS_PER_AMOUNT * 10) / 10.0;
    }

    public void setGrams(double grams) {
        amount = grams / GRAMS_PER_AMOUNT;
    }

    public int getCalories() {
        return (int) Math.round(scaleByAmount(food.getCalories()));
    }

    public double getProtein() {
        return scaleByAmount(food.getProtein());
    }

    public double getCarbs() {
        return scaleByAmount(food.getCarbs());
    }

    public double getFat() {
        return scaleByAmount(food.getFat());
    }

    private double scaleByAmount(Number valuePer100Grams) {
        return valuePer100Grams == null ? 0.0 : valuePer100Grams.doubleValue() * amount;
    }

    public enum MealType {
        BREAKFAST, LUNCH, DINNER, SNACK
    }
}
