package com.calorie.tracker.controller;

import com.calorie.tracker.security.SecurityConfig;
import com.calorie.tracker.service.CalendarService;
import com.calorie.tracker.service.ConsumptionService;
import com.calorie.tracker.service.FoodService;
import com.calorie.tracker.service.UserService;
import com.calorie.tracker.service.WeeklyReportService;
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

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
    private WeeklyReportService weeklyReportService;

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
            "/dashboard?month=abc", "/dashboard?year=1899", "/dashboard?year=2101", "/weekly?date=abc"})
    @WithMockUser(username = "mert")
    void shouldAnswerInvalidDatesWithBadRequest(String url) throws Exception {
        mockMvc.perform(get(url)).andExpect(status().isBadRequest());
        verifyNoInteractions(consumptionService, calendarService);
    }
}
