package com.calorie.tracker.api;

import com.calorie.tracker.entity.Consumption;
import com.calorie.tracker.entity.Food;
import com.calorie.tracker.entity.User;
import com.calorie.tracker.repository.ConsumptionRepository;
import com.calorie.tracker.repository.FoodRepository;
import com.calorie.tracker.repository.UserRepository;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static io.restassured.RestAssured.given;

/** Calls the running application over HTTP, so security, JSON and database access are all real. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Tag("api")
abstract class ApiTestBase {

    protected static final String USERNAME = "api-user";
    protected static final String PASSWORD = "api-password";
    protected static final LocalDate DATE = LocalDate.of(2026, 1, 15);

    @LocalServerPort
    private int port;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected FoodRepository foodRepository;

    @Autowired
    protected ConsumptionRepository consumptionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    protected User user;
    protected Food egg;

    @BeforeEach
    void createData() {
        user = createUser(USERNAME);
        egg = foodRepository.save(new Food(null, "Haşlanmış Yumurta", 155, 12.6, 1.1, 10.6));
    }

    @AfterEach
    void cleanData() {
        consumptionRepository.deleteAll();
        foodRepository.deleteAll();
        userRepository.deleteAll();
    }

    protected RequestSpecification anonymous() {
        return given().spec(new RequestSpecBuilder().setPort(port).setContentType(ContentType.JSON).build());
    }

    protected RequestSpecification authenticated() {
        return anonymous().auth().preemptive().basic(USERNAME, PASSWORD);
    }

    protected User createUser(String username) {
        return userRepository.save(new User(username, passwordEncoder.encode(PASSWORD), 300));
    }

    protected Consumption recordEgg(User owner, double amount) {
        return consumptionRepository.save(
                new Consumption(null, owner, egg, DATE, Consumption.MealType.BREAKFAST, amount));
    }
}
