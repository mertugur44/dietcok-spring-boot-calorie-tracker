package com.calorie.tracker.security;

import com.calorie.tracker.entity.User;
import com.calorie.tracker.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("security")
@Tag("integration")
class LoginLimitIntegrationTest {

    private static final String USERNAME = "limited-user";
    private static final String PASSWORD = "correct-password";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User user;

    @BeforeEach
    void setUp() {
        user = userRepository.save(new User(USERNAME, passwordEncoder.encode(PASSWORD), 2000));
    }

    @AfterEach
    void tearDown() {
        userRepository.delete(user);
    }

    @Test
    void shouldShareLimitBetweenLoginFormAndApi() throws Exception {
        String attacker = "203.0.113.7";
        // A successful login in between must not reset the count.
        logIn(PASSWORD, attacker).andExpect(redirectedUrl("/dashboard"));
        for (int i = 1; i < LoginAttemptLimiter.MAX_FAILURES; i++) {
            logIn("wrong", attacker).andExpect(redirectedUrl("/login?error"));
        }
        logIn(PASSWORD, attacker).andExpect(redirectedUrl("/dashboard"));
        callApi("wrong", attacker).andExpect(status().isUnauthorized());

        logIn(PASSWORD, attacker).andExpect(redirectedUrl("/login?blocked"));
        callApi(PASSWORD, attacker).andExpect(status().isTooManyRequests());
        logIn(PASSWORD, "203.0.113.8").andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    void shouldExplainBlockOnLoginPage() throws Exception {
        mockMvc.perform(get("/login?blocked"))
                .andExpect(content().string(containsString("Çok fazla hatalı deneme yapıldı.")));
    }

    private ResultActions logIn(String password, String address) throws Exception {
        return mockMvc.perform(post("/login").with(csrf()).with(request -> {
            request.setRemoteAddr(address);
            return request;
        }).param("username", USERNAME).param("password", password));
    }

    private ResultActions callApi(String password, String address) throws Exception {
        return mockMvc.perform(get("/api/foods").with(httpBasic(USERNAME, password)).with(request -> {
            request.setRemoteAddr(address);
            return request;
        }));
    }
}
