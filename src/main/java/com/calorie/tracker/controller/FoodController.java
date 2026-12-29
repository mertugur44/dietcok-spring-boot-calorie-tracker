package com.calorie.tracker.controller;

import com.calorie.tracker.entity.User;
import com.calorie.tracker.service.FoodService;
import com.calorie.tracker.service.UserService;
import com.calorie.tracker.service.dto.FoodForm;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/foods")
public class FoodController {

    private final FoodService foodService;
    private final UserService userService;

    public FoodController(FoodService foodService, UserService userService) {
        this.foodService = foodService;
        this.userService = userService;
    }

    @GetMapping
    public String customFoods(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("foodForm", new FoodForm());
        return foodsPage(currentUser(userDetails), model);
    }

    @PostMapping
    public String addFood(@Valid @ModelAttribute FoodForm foodForm, BindingResult bindingResult,
            @AuthenticationPrincipal UserDetails userDetails, Model model, RedirectAttributes redirectAttributes) {
        User user = currentUser(userDetails);
        if (!bindingResult.hasErrors()) {
            try {
                foodService.addCustomFood(user, foodForm);
                redirectAttributes.addFlashAttribute("success", "Besin eklendi.");
                return "redirect:/foods";
            } catch (IllegalArgumentException ex) {
                bindingResult.reject("food", ex.getMessage());
            }
        }
        return foodsPage(user, model);
    }

    @PostMapping("/{id}/delete")
    public String deleteFood(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            foodService.deleteCustomFood(currentUser(userDetails), id);
            redirectAttributes.addFlashAttribute("success", "Besin silindi.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/foods";
    }

    private String foodsPage(User user, Model model) {
        model.addAttribute("foods", foodService.getCustomFoods(user));
        return "foods";
    }

    private User currentUser(UserDetails userDetails) {
        return userService.findByUsername(userDetails.getUsername());
    }
}
