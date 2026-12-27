package io.github.logeshlodi.selenium.lesson17_page_objects.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.lesson17_page_objects.components.NavBar;

/**
 * What every page object shares: the driver, one wait, small helpers and the navigation bar.
 *
 * <p>Keep a base class this thin. When it grows into a "god class" with every helper the team
 * ever wrote, move helpers into components or small utility classes instead (composition over
 * inheritance).
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    /** The navigation bar is a component: the same object on every page that has one. */
    public NavBar navBar() {
        return new NavBar(driver, driver.findElement(By.id("nav-bar")));
    }

    public String title() {
        return driver.getTitle();
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void type(By locator, String text) {
        WebElement field = visible(locator);
        field.clear();
        field.sendKeys(text);
    }
}
