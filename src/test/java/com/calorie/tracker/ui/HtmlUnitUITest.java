package com.calorie.tracker.ui;

import com.calorie.tracker.entity.User;
import com.calorie.tracker.repository.UserRepository;
import com.gargoylesoftware.htmlunit.WebClient;
import com.gargoylesoftware.htmlunit.html.HtmlElement;
import com.gargoylesoftware.htmlunit.html.HtmlInput;
import com.gargoylesoftware.htmlunit.html.HtmlPage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Tag("ui")
@Tag("regression")
class HtmlUnitUITest {

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldRenderLoginPageStructure() throws Exception {
        try (WebClient webClient = new WebClient()) {
            webClient.getOptions().setCssEnabled(false);
            webClient.getOptions().setJavaScriptEnabled(false);

            HtmlPage page = webClient.getPage("http://localhost:" + port + "/login");
            String pageContent = page.asNormalizedText();

            assertTrue(pageContent.contains("Giriş Yap"));
            assertTrue(pageContent.contains("Kullanıcı Adı"));
        }
    }

    @Test
    void shouldRenderFriendlyErrorPageForLoggedInUser() throws Exception {
        userRepository.save(new User("uiuser", passwordEncoder.encode("password"), 2000));

        try (WebClient webClient = new WebClient()) {
            webClient.getOptions().setCssEnabled(false);
            webClient.getOptions().setJavaScriptEnabled(false);
            webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);

            HtmlPage login = webClient.getPage("http://localhost:" + port + "/login");
            login.<HtmlInput>getElementByName("username").type("uiuser");
            login.<HtmlInput>getElementByName("password").type("password");
            login.<HtmlElement>querySelector("button[type=submit]").click();

            HtmlPage badRequest = webClient.getPage("http://localhost:" + port + "/day/abc");
            assertEquals(400, badRequest.getWebResponse().getStatusCode());
            assertTrue(badRequest.asNormalizedText().contains("Geçersiz istek"));

            HtmlPage notFound = webClient.getPage("http://localhost:" + port + "/yok");
            assertEquals(404, notFound.getWebResponse().getStatusCode());
            assertTrue(notFound.asNormalizedText().contains("Sayfa bulunamadı"));
        }
    }
}
