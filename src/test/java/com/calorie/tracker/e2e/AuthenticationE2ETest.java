package com.calorie.tracker.e2e;

import com.calorie.tracker.e2e.pages.DashboardPage;
import com.calorie.tracker.e2e.pages.LoginPage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfSystemProperty(named = "e2e", matches = "true")
class AuthenticationE2ETest extends E2ETestBase {

    @Test
    void shouldRegisterAndLogin() {
        DashboardPage dashboard = openLoginPage()
                .goToRegister()
                .register("e2e-new-user", PASSWORD, 2200)
                .loginAs("e2e-new-user", PASSWORD);

        assertThat(dashboard.welcomeMessage()).contains("e2e-new-user");
    }

    @Test
    void shouldRejectWrongPassword() {
        createUser("e2e-user");

        LoginPage login = openLoginPage().loginExpectingFailure("e2e-user", "wrong-password");

        assertThat(login.errorMessage()).contains("Kullanıcı adı veya şifre hatalı.");
    }

    @Test
    void shouldRequireLoginAgainAfterLogout() {
        LoginPage login = loginAsNewUser("e2e-user").logout();
        assertThat(login.successMessage()).contains("Başarıyla çıkış yaptınız.");

        driver.get(baseUrl() + "/dashboard");

        assertThat(driver.getCurrentUrl()).isEqualTo(baseUrl() + "/login");
    }
}
