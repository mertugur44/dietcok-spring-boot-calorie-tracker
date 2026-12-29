package com.calorie.tracker.controller;

import com.calorie.tracker.entity.Consumption;
import com.calorie.tracker.service.ConsumptionService;
import com.calorie.tracker.service.FoodService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/consumption")
public class ConsumptionController {

    private final ConsumptionService consumptionService;
    private final FoodService foodService;

    public ConsumptionController(ConsumptionService consumptionService, FoodService foodService) {
        this.consumptionService = consumptionService;
        this.foodService = foodService;
    }

    @PostMapping("/add")
    public String addConsumption(@RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate date,
            @RequestParam Long foodId,
            @RequestParam Consumption.MealType mealType,
            @RequestParam Double grams,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            consumptionService.addConsumption(userDetails.getUsername(), foodId, date, mealType, grams);
            redirectAttributes.addFlashAttribute("success", "Besin kaydı eklendi.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/day/" + date;
    }

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails, Model model) {
        Consumption consumption = consumptionService.getOwnConsumption(userDetails.getUsername(), id);
        model.addAttribute("consumption", consumption);
        model.addAttribute("foods", foodService.getVisibleFoods(consumption.getUser()));
        return "consumption-edit";
    }

    @PostMapping("/{id}/edit")
    public String updateConsumption(@PathVariable Long id,
            @RequestParam Long foodId,
            @RequestParam Consumption.MealType mealType,
            @RequestParam Double grams,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            Consumption updated = consumptionService.updateConsumption(userDetails.getUsername(), id, foodId, mealType,
                    grams);
            redirectAttributes.addFlashAttribute("success", "Besin kaydı güncellendi.");
            return "redirect:/day/" + updated.getDate();
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/consumption/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteConsumption(@PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate date,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            consumptionService.deleteConsumption(userDetails.getUsername(), id);
            redirectAttributes.addFlashAttribute("success", "Besin kaydı silindi.");
        } catch (IllegalArgumentException | AccessDeniedException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/day/" + date;
    }
}
