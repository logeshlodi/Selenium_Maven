package io.github.logeshlodi.selenium.lesson17_page_objects.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page Object for secure.html, the page after a successful login. */
public class SecureAreaPage extends BasePage {

    private static final By WELCOME = By.id("welcome");

    public SecureAreaPage(WebDriver driver) {
        super(driver);
        // Check we really are on this page, so a wrong turn fails here with a clear message.
        wait.until(ExpectedConditions.textMatches(WELCOME, java.util.regex.Pattern.compile("Welcome, .+")));
    }

    public String welcomeText() {
        return driver.findElement(WELCOME).getText();
    }
}
