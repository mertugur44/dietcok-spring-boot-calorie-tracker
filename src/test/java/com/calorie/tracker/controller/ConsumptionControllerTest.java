package com.calorie.tracker.controller;

import com.calorie.tracker.entity.Consumption;
import com.calorie.tracker.security.SecurityConfig;
import com.calorie.tracker.service.ConsumptionService;
import com.calorie.tracker.service.FoodService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ConsumptionController.class)
@Import(SecurityConfig.class)
@Tag("controller")
class ConsumptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsumptionService consumptionService;

    @MockitoBean
    private FoodService foodService;

    @Test
    @WithMockUser(username = "mert")
    void shouldAddConsumption() throws Exception {
        LocalDate date = LocalDate.now();
        mockMvc.perform(post("/consumption/add")
                        .with(csrf())
                        .param("date", date.toString())
                        .param("foodId", "1")
                        .param("mealType", "BREAKFAST")
                        .param("grams", "100"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/day/" + date))
                .andExpect(flash().attribute("success", "Besin kaydı eklendi."));

        verify(consumptionService).addConsumption("mert", 1L, date, Consumption.MealType.BREAKFAST, 100.0);
    }

    @Test
    @WithMockUser(username = "mert")
    void shouldReturnValidationMessageWhenConsumptionCannotBeAdded() throws Exception {
        LocalDate date = LocalDate.now();
        doThrow(new IllegalArgumentException("Miktar 0,1-5000 gram arasında olmalıdır."))
                .when(consumptionService).addConsumption(
                        eq("mert"), eq(1L), eq(date), eq(Consumption.MealType.BREAKFAST), any(Double.class));

        mockMvc.perform(post("/consumption/add")
                        .with(csrf())
                        .param("date", date.toString())
                        .param("foodId", "1")
                        .param("mealType", "BREAKFAST")
                        .param("grams", "0"))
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

    @Test
    @WithMockUser(username = "mert")
    void shouldReturnToEditedDay() throws Exception {
        Consumption updated = new Consumption();
        updated.setDate(LocalDate.of(2026, 1, 15));
        when(consumptionService.updateConsumption("mert", 10L, 2L, Consumption.MealType.DINNER, 250.0))
                .thenReturn(updated);

        mockMvc.perform(post("/consumption/10/edit").with(csrf())
                        .param("foodId", "2").param("mealType", "DINNER").param("grams", "250"))
                .andExpect(redirectedUrl("/day/2026-01-15"))
                .andExpect(flash().attribute("success", "Besin kaydı güncellendi."));
    }

    @Test
    @WithMockUser(username = "mert")
    void shouldStayOnEditPageWhenUpdateIsInvalid() throws Exception {
        when(consumptionService.updateConsumption("mert", 10L, 2L, Consumption.MealType.DINNER, 0.0))
                .thenThrow(new IllegalArgumentException("geçersiz"));

        mockMvc.perform(post("/consumption/10/edit").with(csrf())
                        .param("foodId", "2").param("mealType", "DINNER").param("grams", "0"))
                .andExpect(redirectedUrl("/consumption/10/edit"))
                .andExpect(flash().attribute("error", "geçersiz"));
    }
}
