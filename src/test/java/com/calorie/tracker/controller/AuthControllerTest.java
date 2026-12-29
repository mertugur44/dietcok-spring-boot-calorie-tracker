package com.calorie.tracker.controller;

import com.calorie.tracker.security.SecurityConfig;
import com.calorie.tracker.service.UserService;
import com.calorie.tracker.service.dto.UserRegistrationDto;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
@Tag("controller")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void shouldShowLoginPage() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void shouldShowRegisterPage() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("user"));
    }

    @Test
    void shouldRegisterValidUser() throws Exception {
        doNothing().when(userService).registerUser(any(UserRegistrationDto.class));

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("username", "newuser")
                        .param("password", "password")
                        .param("dailyCalorieGoal", "2000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?success"));
    }

    @ParameterizedTest
    @CsvSource({
            "ab, password, 2000",
            "'  a  ', password, 2000",
            "newuser, 12345, 2000",
            "newuser, şşşşşşşşşşşşşşşşşşşşşşşşşşşşşşşşşşşşş, 2000", // 37 characters, 74 bytes
            "newuser, password, 0",
            "newuser, password, 10001"
    })
    void shouldRejectInvalidRegistrationInput(String username, String password, String calorieGoal) throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("username", username)
                        .param("password", password)
                        .param("dailyCalorieGoal", calorieGoal))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("error"));

        verifyNoInteractions(userService);
    }

    @Test
    void shouldShowServiceValidationError() throws Exception {
        doThrow(new IllegalArgumentException("Bu kullanıcı adı zaten kullanılıyor."))
                .when(userService).registerUser(any(UserRegistrationDto.class));

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("username", "existing")
                        .param("password", "password")
                        .param("dailyCalorieGoal", "2000"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attribute("error", "Bu kullanıcı adı zaten kullanılıyor."));
    }
}
