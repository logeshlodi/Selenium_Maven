package io.github.logeshlodi.selenium.lesson15_cookies;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 15: cookies. Add, read and delete them through {@code driver.manage()}.
 *
 * <p>A cookie belongs to a domain, so open a page of that site first. A common enterprise use:
 * log in once through the API, add the session cookie, and skip the login page in every test.
 */
@BrowserTest
@DisplayName("Topic 15: cookies")
class CookiesTest {

    private WebDriver driver;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        driver.get(site.url("welcome.html"));
    }

    @Test
    @DisplayName("add, read and delete a cookie")
    void addReadDelete() {
        driver.manage().addCookie(new Cookie.Builder("session", "abc123").path("/").build());

        assertThat(driver.manage().getCookieNamed("session").getValue()).isEqualTo("abc123");
        // The page's own JavaScript sees the same cookie.
        assertThat((String) ((JavascriptExecutor) driver).executeScript("return document.cookie;")).contains("session=abc123");

        driver.manage().deleteCookieNamed("session");
        assertThat(driver.manage().getCookieNamed("session")).isNull();
    }

    @Test
    @DisplayName("delete every cookie of the site")
    void deleteAll() {
        driver.manage().addCookie(new Cookie("theme", "dark"));
        driver.manage().addCookie(new Cookie("language", "en"));
        assertThat(driver.manage().getCookies()).extracting(Cookie::getName).contains("theme", "language");

        driver.manage().deleteAllCookies();

        assertThat(driver.manage().getCookies()).isEmpty();
    }
}
