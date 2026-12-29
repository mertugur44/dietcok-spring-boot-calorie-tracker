package com.calorie.tracker.api;

import io.restassured.http.ContentType;
import io.restassured.http.Method;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;

class ApiSecurityTest extends ApiTestBase {

    private static final Pattern CSRF_FIELD = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");

    @ParameterizedTest
    @CsvSource({
            "GET, /api/foods",
            "GET, /api/days/2026-01-15",
            "POST, /api/consumptions",
            "DELETE, /api/consumptions/1",
            "GET, /api/unknown"
    })
    void shouldRejectAnonymousRequestsWithoutBrowserPrompt(Method method, String path) {
        anonymous().when().request(method, path)
                .then().statusCode(401).header("WWW-Authenticate", nullValue());
    }

    @Test
    void shouldRejectWrongPassword() {
        anonymous().auth().preemptive().basic(USERNAME, "wrong-password")
                .when().get("/api/foods")
                .then().statusCode(401).header("WWW-Authenticate", nullValue());
    }

    @Test
    void shouldNotAcceptWebLoginSession() {
        Response loginPage = anonymous().when().get("/login");
        String csrfToken = csrfToken(loginPage.asString());
        Response login = anonymous().contentType(ContentType.URLENC).redirects().follow(false)
                .cookies(loginPage.cookies())
                .formParam("username", USERNAME).formParam("password", PASSWORD).formParam("_csrf", csrfToken)
                .when().post("/login");

        anonymous().redirects().follow(false).cookies(login.cookies())
                .when().get("/dashboard").then().statusCode(200);
        anonymous().cookies(login.cookies())
                .when().get("/api/foods").then().statusCode(401);
    }

    @Test
    void shouldNotCreateSession() {
        authenticated().when().get("/api/foods")
                .then().statusCode(200).header("Set-Cookie", nullValue());
    }

    private String csrfToken(String html) {
        Matcher matcher = CSRF_FIELD.matcher(html);
        assertThat(matcher.find()).as("login form has a CSRF field").isTrue();
        return matcher.group(1);
    }
}
