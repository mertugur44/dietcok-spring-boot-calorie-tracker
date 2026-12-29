package com.calorie.tracker.integration;

import com.calorie.tracker.repository.UserRepository;
import com.calorie.tracker.service.UserService;
import com.calorie.tracker.service.dto.UserRegistrationDto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Tag("integration")
class ConcurrentRegistrationIntegrationTest {

    private static final String USERNAME = "concurrentUser";
    private static final int ATTEMPTS = 8;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @AfterEach
    void tearDown() {
        userRepository.findByUsername(USERNAME).ifPresent(userRepository::delete);
    }

    @Test
    void shouldRegisterUsernameOnlyOnce() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(ATTEMPTS);
        List<Throwable> failures = new ArrayList<>();
        try {
            List<Future<?>> attempts = new ArrayList<>();
            for (int i = 0; i < ATTEMPTS; i++) {
                attempts.add(executor.submit(() -> {
                    start.await();
                    userService.registerUser(registration());
                    return null;
                }));
            }
            start.countDown();
            for (Future<?> attempt : attempts) {
                try {
                    attempt.get();
                } catch (ExecutionException ex) {
                    failures.add(ex.getCause());
                }
            }
        } finally {
            executor.shutdownNow();
        }

        assertThat(failures).hasSize(ATTEMPTS - 1).allSatisfy(failure -> assertThat(failure)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Bu kullanıcı adı zaten kullanılıyor."));
        assertThat(userRepository.findByUsername(USERNAME)).isPresent();
    }

    private UserRegistrationDto registration() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setUsername(USERNAME);
        dto.setPassword("password");
        dto.setDailyCalorieGoal(2000);
        return dto;
    }
}
