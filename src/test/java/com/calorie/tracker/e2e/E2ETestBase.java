package com.calorie.tracker.e2e;

import com.calorie.tracker.e2e.pages.DashboardPage;
import com.calorie.tracker.e2e.pages.LoginPage;
import com.calorie.tracker.entity.User;
import com.calorie.tracker.repository.ConsumptionRepository;
import com.calorie.tracker.repository.FoodRepository;
import com.calorie.tracker.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** Starts the application on a random port and gives every test its own browser and clean data. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Tag("e2e")
@EnabledIfSystemProperty(named = "e2e", matches = "true")
abstract class E2ETestBase {

    protected static final String PASSWORD = "e2e-password";

    private static final Path SCREENSHOT_DIRECTORY = Path.of("target", "e2e-screenshots");

    @RegisterExtension
    final AfterTestExecutionCallback screenshotOnFailure = this::saveScreenshotOnFailure;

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

    protected WebDriver driver;

    @BeforeEach
    void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,1000");
        // Chrome's password prompts, such as the leaked password warning, swallow clicks after login.
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        driver = new ChromeDriver(options);
    }

    @AfterEach
    void quitBrowserAndCleanData() {
        if (driver != null) {
            driver.quit();
        }
        consumptionRepository.deleteAll();
        foodRepository.deleteAll();
        userRepository.deleteAll();
    }

    protected String baseUrl() {
        return "http://localhost:" + port;
    }

    protected LoginPage openLoginPage() {
        return LoginPage.open(driver, baseUrl());
    }

    protected User createUser(String username) {
        return userRepository.save(new User(username, passwordEncoder.encode(PASSWORD), 2000));
    }

    protected DashboardPage loginAsNewUser(String username) {
        createUser(username);
        return openLoginPage().loginAs(username, PASSWORD);
    }

    private void saveScreenshotOnFailure(ExtensionContext context) throws IOException {
        if (context.getExecutionException().isPresent() && driver instanceof TakesScreenshot browser) {
            Files.createDirectories(SCREENSHOT_DIRECTORY);
            String name = context.getRequiredTestClass().getSimpleName() + "." + context.getRequiredTestMethod().getName();
            Files.write(SCREENSHOT_DIRECTORY.resolve(name + ".png"), browser.getScreenshotAs(OutputType.BYTES));
        }
    }
}
