package com.calorie.tracker.controller;

import com.calorie.tracker.entity.Consumption;
import com.calorie.tracker.security.SecurityConfig;
import com.calorie.tracker.service.CalendarService;
import com.calorie.tracker.service.ConsumptionService;
import com.calorie.tracker.service.FoodService;
import com.calorie.tracker.service.UserService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DashboardController.class)
@Import(SecurityConfig.class)
@Tag("controller")
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsumptionService consumptionService;

    @MockitoBean
    private CalendarService calendarService;

    @MockitoBean
    private FoodService foodService;

    @MockitoBean
    private UserService userService;

    @Test
    @WithMockUser(username = "mert")
    void shouldRedirectHomeToDashboard() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/day/abc", "/day/2026-02-30", "/dashboard?month=0", "/dashboard?month=13",
            "/dashboard?month=abc", "/dashboard?year=1899", "/dashboard?year=2101"})
    @WithMockUser(username = "mert")
    void shouldAnswerInvalidDatesWithBadRequest(String url) throws Exception {
        mockMvc.perform(get(url)).andExpect(status().isBadRequest());
        verifyNoInteractions(consumptionService, calendarService);
    }

    @Test
    @WithMockUser(username = "mert")
    void shouldAddConsumption() throws Exception {
        LocalDate date = LocalDate.now();
        mockMvc.perform(post("/consumption/add")
                        .with(csrf())
                        .param("date", date.toString())
                        .param("foodId", "1")
                        .param("mealType", "BREAKFAST")
                        .param("amount", "1.0"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/day/" + date))
                .andExpect(flash().attribute("success", "Besin kaydı eklendi."));

        verify(consumptionService).addConsumption("mert", 1L, date, Consumption.MealType.BREAKFAST, 1.0);
    }

    @Test
    @WithMockUser(username = "mert")
    void shouldReturnValidationMessageWhenConsumptionCannotBeAdded() throws Exception {
        LocalDate date = LocalDate.now();
        doThrow(new IllegalArgumentException("Miktar 0'dan büyük olmalıdır."))
                .when(consumptionService).addConsumption(
                        eq("mert"), eq(1L), eq(date), eq(Consumption.MealType.BREAKFAST), any(Double.class));

        mockMvc.perform(post("/consumption/add")
                        .with(csrf())
                        .param("date", date.toString())
                        .param("foodId", "1")
                        .param("mealType", "BREAKFAST")
                        .param("amount", "0"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    @WithMockUser(username = "mert")
    void shouldDeleteConsumptionWithPostRequest() throws Exception {
        LocalDate date = LocalDate.now();
        doNothing().when(consumptionService).deleteConsumption("mert", 10L);

        mockMvc.perform(post("/consumption/10/delete")
                        .with(csrf())
                        .param("date", date.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/day/" + date))
                .andExpect(flash().attribute("success", "Besin kaydı silindi."));
    }
}
