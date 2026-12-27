package io.github.logeshlodi.selenium.lesson17_page_objects;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;
import io.github.logeshlodi.selenium.lesson17_page_objects.pages.LoginPage;
import io.github.logeshlodi.selenium.lesson17_page_objects.pages.PageFactoryLoginPage;
import io.github.logeshlodi.selenium.lesson17_page_objects.pages.SecureAreaPage;

/**
 * Topic 17: Page Object Model, Page Components and a fluent API.
 *
 * <p>Compare these tests with topic 16, which uses locators directly: these read like the
 * steps a user takes, and no locator appears in a test.
 */
@BrowserTest
@DisplayName("Topic 17: page objects")
class PageObjectsTest {

    @Test
    @Tag("smoke")
    @DisplayName("log in, see the secure area, log out")
    void loginAndLogout(WebDriver driver, PracticeSite site) {
        SecureAreaPage secure = new LoginPage(driver).open(site.url("login.html")).loginAs("student", "Password123");

        assertThat(secure.welcomeText()).isEqualTo("Welcome, student");
        assertThat(secure.navBar().userName()).isEqualTo("student");

        LoginPage login = secure.navBar().logout();
        assertThat(login.message()).isEqualTo("You logged out");
    }

    @Test
    @DisplayName("a wrong password keeps the user on the login page")
    void wrongPassword(WebDriver driver, PracticeSite site) {
        LoginPage page = new LoginPage(driver).open(site.url("login.html")).loginExpectingError("student", "nope");

        assertThat(page.message()).isEqualTo("Your password is invalid!");
        assertThat(page.title()).isEqualTo("Login");
    }

    @Test
    @DisplayName("the same check with a PageFactory page object")
    void pageFactoryStyle(WebDriver driver, PracticeSite site) {
        driver.get(site.url("login.html"));

        assertThat(new PageFactoryLoginPage(driver).loginExpectingError("nobody", "x").message())
                .isEqualTo("Your username is invalid!");
    }
}
