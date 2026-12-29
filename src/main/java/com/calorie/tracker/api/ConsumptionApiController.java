package com.calorie.tracker.api;

import com.calorie.tracker.api.dto.ConsumptionResponse;
import com.calorie.tracker.api.dto.CreateConsumptionRequest;
import com.calorie.tracker.api.dto.DailySummaryResponse;
import com.calorie.tracker.entity.User;
import com.calorie.tracker.service.ConsumptionService;
import com.calorie.tracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
public class ConsumptionApiController {

    private final ConsumptionService consumptionService;
    private final UserService userService;

    public ConsumptionApiController(ConsumptionService consumptionService, UserService userService) {
        this.consumptionService = consumptionService;
        this.userService = userService;
    }

    @GetMapping("/days/{date}")
    public DailySummaryResponse getDay(@PathVariable @DateTimeFormat(iso = ISO.DATE) LocalDate date,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return DailySummaryResponse.from(consumptionService.getDailySummary(user, date), user.getDailyCalorieGoal());
    }

    @PostMapping("/consumptions")
    @ResponseStatus(HttpStatus.CREATED)
    public ConsumptionResponse addConsumption(@Valid @RequestBody CreateConsumptionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ConsumptionResponse.from(consumptionService.addConsumption(userDetails.getUsername(), request.foodId(),
                request.date(), request.mealType(), request.amount()));
    }

    @DeleteMapping("/consumptions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteConsumption(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        consumptionService.deleteConsumption(userDetails.getUsername(), id);
    }
}
