package io.github.logeshlodi.selenium.lesson17_page_objects.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for login.html.
 *
 * <p>Tests talk to the page in its own words ({@code loginAs}, {@code errorMessage}); only this
 * class knows the locators. When the HTML changes, one class changes, not every test.
 *
 * <p>Each method returns the page the user lands on: a successful login returns a
 * {@link SecureAreaPage}, a failed one stays on {@code LoginPage}. That makes the flow readable
 * and lets calls chain (a fluent API). Page objects hold no assertions; tests decide what to check.
 */
public class LoginPage extends BasePage {

    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By SUBMIT = By.cssSelector("[data-testid='login-button']");
    private static final By FLASH = By.id("flash");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String url) {
        driver.get(url);
        visible(USERNAME);
        return this;
    }

    public SecureAreaPage loginAs(String username, String password) {
        submit(username, password);
        wait.until(ExpectedConditions.urlContains("secure.html"));
        return new SecureAreaPage(driver);
    }

    public LoginPage loginExpectingError(String username, String password) {
        submit(username, password);
        return this;
    }

    public String message() {
        return visible(FLASH).getText();
    }

    private void submit(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        driver.findElement(SUBMIT).click();
    }
}
