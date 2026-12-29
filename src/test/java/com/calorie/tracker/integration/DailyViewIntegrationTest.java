package com.calorie.tracker.integration;

import com.calorie.tracker.entity.Consumption;
import com.calorie.tracker.entity.Food;
import com.calorie.tracker.entity.User;
import com.calorie.tracker.repository.ConsumptionRepository;
import com.calorie.tracker.repository.FoodRepository;
import com.calorie.tracker.repository.UserRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("integration")
class DailyViewIntegrationTest {

    private static final LocalDate DATE = LocalDate.of(2026, 1, 15);
    private static final int ENTRY_COUNT = 5;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private ConsumptionRepository consumptionRepository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @BeforeEach
    void setUp() {
        User owner = userRepository.save(new User("dailyViewUser", "encoded", 2000));
        for (int i = 0; i < ENTRY_COUNT; i++) {
            Food food = foodRepository.save(new Food(null, "Besin " + i, 155, 12.6, 1.1, 10.6));
            consumptionRepository.save(
                    new Consumption(null, owner, food, DATE, Consumption.MealType.LUNCH, 1.5));
        }
    }

    @AfterEach
    void tearDown() {
        consumptionRepository.deleteAll();
        foodRepository.deleteAll();
        userRepository.findByUsername("dailyViewUser").ifPresent(userRepository::delete);
    }

    @Test
    void shouldRenderRowsAndTotalsWithSameRounding() throws Exception {
        // 155 kcal x 1.5 = 232.5, shown as 233 in every row and 5 x 233 in the totals.
        mockMvc.perform(get("/day/" + DATE).with(user("dailyViewUser")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(">233</td>")))
                .andExpect(content().string(containsString("1165 kcal")))
                .andExpect(content().string(containsString("<div class=\"summary-stat-big\">1165</div>")));
    }

    @Test
    void shouldAnswerDateOutsideSupportedRangeWithBadRequest() throws Exception {
        mockMvc.perform(get("/day/{date}", "+999999999-01-01").with(user("dailyViewUser")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldNotIssueQueriesPerEntry() throws Exception {
        assertThat(countStatements("/day/" + DATE)).as("user, consumptions with foods, food list").isEqualTo(3);
        assertThat(countStatements("/dashboard?year=2026&month=1")).as("user, consumptions with foods").isEqualTo(2);
    }

    private long countStatements(String url) throws Exception {
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        try {
            mockMvc.perform(get(url).with(user("dailyViewUser"))).andExpect(status().isOk());
            return statistics.getPrepareStatementCount();
        } finally {
            statistics.setStatisticsEnabled(false);
        }
    }
}
