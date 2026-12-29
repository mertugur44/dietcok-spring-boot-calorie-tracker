package com.calorie.tracker.integration;

import com.calorie.tracker.entity.Consumption;
import com.calorie.tracker.entity.Food;
import com.calorie.tracker.entity.User;
import com.calorie.tracker.repository.ConsumptionRepository;
import com.calorie.tracker.repository.FoodRepository;
import com.calorie.tracker.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("integration")
class CustomFoodIntegrationTest {

    private static final LocalDate DATE = LocalDate.of(2026, 1, 15);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private ConsumptionRepository consumptionRepository;

    private User owner;
    private User stranger;
    private Food customFood;

    @BeforeEach
    void setUp() {
        owner = userRepository.save(new User("foodOwner", "encoded", 2000));
        stranger = userRepository.save(new User("foodStranger", "encoded", 2000));
        foodRepository.save(new Food(null, "Elma", 52, 0.3, 13.8, 0.2));
        customFood = new Food(null, "Ev Böreği", 280, 8.0, 30.0, 14.0);
        customFood.setOwner(owner);
        customFood = foodRepository.save(customFood);
    }

    @AfterEach
    void tearDown() {
        consumptionRepository.deleteAll();
        foodRepository.deleteAll();
        userRepository.delete(owner);
        userRepository.delete(stranger);
    }

    @Test
    void shouldOfferCustomFoodOnlyToItsOwner() throws Exception {
        mockMvc.perform(get("/day/" + DATE).with(user("foodOwner")))
                .andExpect(content().string(containsString("Ev Böreği")));
        mockMvc.perform(get("/day/" + DATE).with(user("foodStranger")))
                .andExpect(content().string(containsString("Elma")))
                .andExpect(content().string(not(containsString("Ev Böreği"))));
    }

    @Test
    void shouldNotLetStrangerRecordOrDeleteCustomFood() throws Exception {
        mockMvc.perform(post("/consumption/add").with(user("foodStranger")).with(csrf())
                        .param("date", DATE.toString()).param("foodId", customFood.getId().toString())
                        .param("mealType", "LUNCH").param("grams", "100"))
                .andExpect(flash().attribute("error", "Besin bulunamadı."));
        mockMvc.perform(post("/foods/{id}/delete", customFood.getId()).with(user("foodStranger")).with(csrf()))
                .andExpect(flash().attribute("error", "Besin bulunamadı."));

        assertThat(consumptionRepository.count()).isZero();
        assertThat(foodRepository.existsById(customFood.getId())).isTrue();
    }

    @Test
    void shouldAddFoodAndAllowSameNameForDifferentUsers() throws Exception {
        addFood("foodStranger", "Ev Böreği", "300", "10", "30", "15").andExpect(redirectedUrl("/foods"));

        mockMvc.perform(get("/foods").with(user("foodStranger")))
                .andExpect(content().string(containsString("300 kcal")))
                .andExpect(content().string(not(containsString("280 kcal"))));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "ev böreği | 100 | 1  | 1  | 1  | Bu adda bir besin zaten var.",
            "ELMA      | 100 | 1  | 1  | 1  | Bu adda bir besin zaten var.",
            "x         | 100 | 1  | 1  | 1  | Besin adı 2-100 karakter arasında olmalıdır.",
            "Yeni      | 901 | 1  | 1  | 1  | Kalori 0-900 arasında olmalıdır.",
            "Yeni      | 100 | -1 | 1  | 1  | Protein 0-100 gram arasında olmalıdır.",
            "Yeni      | 100 | 50 | 50 | 1  | Protein, karbonhidrat ve yağ toplamı 100 gramı aşamaz.",
            "Yeni      | abc | 1  | 1  | 1  | Geçerli bir sayı girin."
    })
    void shouldExplainRejectedFood(String name, String calories, String protein, String carbs, String fat,
            String message) throws Exception {
        long before = foodRepository.count();

        addFood("foodOwner", name, calories, protein, carbs, fat)
                .andExpect(status().isOk()).andExpect(content().string(containsString(message)));

        assertThat(foodRepository.count()).isEqualTo(before);
    }

    @Test
    void shouldOpenEditPageOnlyForOwnRecord() throws Exception {
        Consumption record = consumptionRepository.save(
                new Consumption(null, owner, customFood, DATE, Consumption.MealType.DINNER, 1.25));
        String url = "/consumption/" + record.getId() + "/edit";

        mockMvc.perform(get(url).with(user("foodOwner")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"125.0\"")))
                .andExpect(content().string(containsString("<option value=\"DINNER\" selected=\"selected\">")));
        mockMvc.perform(get(url).with(user("foodStranger"))).andExpect(status().isForbidden());
        mockMvc.perform(get("/consumption/0/edit").with(user("foodOwner"))).andExpect(status().isNotFound());
    }

    @Test
    void shouldDrawWeeklyReport() throws Exception {
        consumptionRepository.save(new Consumption(null, owner, customFood, DATE, Consumption.MealType.DINNER, 10.0));

        mockMvc.perform(get("/weekly").param("date", DATE.toString()).with(user("foodOwner")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("12.01.2026 – 18.01.2026")))
                .andExpect(content().string(containsString("15 Ocak Perşembe: 2800 kcal")))
                .andExpect(content().string(containsString("Hedef 2000")))
                .andExpect(content().string(containsString("▲ Hedef aşıldı")));
        mockMvc.perform(get("/weekly").param("date", "+999999999-01-01").with(user("foodOwner")))
                .andExpect(status().isBadRequest());
    }

    private ResultActions addFood(String username, String name, String calories, String protein, String carbs,
            String fat) throws Exception {
        return mockMvc.perform(post("/foods").with(user(username)).with(csrf())
                .param("name", name).param("calories", calories).param("protein", protein).param("carbs", carbs)
                .param("fat", fat));
    }
}
