package com.calorie.tracker.api;

import com.calorie.tracker.api.dto.FoodResponse;
import com.calorie.tracker.service.FoodService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/foods")
public class FoodApiController {

    private final FoodService foodService;

    public FoodApiController(FoodService foodService) {
        this.foodService = foodService;
    }

    @GetMapping
    public List<FoodResponse> searchFoods(@RequestParam(defaultValue = "") String name) {
        return foodService.searchFoods(name).stream().map(FoodResponse::from).toList();
    }
}
