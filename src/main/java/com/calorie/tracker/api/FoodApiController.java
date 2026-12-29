package com.calorie.tracker.api;

import com.calorie.tracker.api.dto.FoodResponse;
import com.calorie.tracker.entity.User;
import com.calorie.tracker.service.FoodService;
import com.calorie.tracker.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/foods")
public class FoodApiController {

    private final FoodService foodService;
    private final UserService userService;

    public FoodApiController(FoodService foodService, UserService userService) {
        this.foodService = foodService;
        this.userService = userService;
    }

    @GetMapping
    public List<FoodResponse> searchFoods(@RequestParam(defaultValue = "") String name,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return foodService.searchFoods(user, name).stream().map(FoodResponse::from).toList();
    }
}
