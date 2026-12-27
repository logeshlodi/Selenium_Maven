package io.github.logeshlodi.selenium.lesson17_page_objects.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import io.github.logeshlodi.selenium.lesson17_page_objects.pages.LoginPage;

/**
 * Page Component: a part that appears on many pages, here the navigation bar.
 *
 * <p>The component searches only inside its own root element, so the same locator
 * ({@code [data-testid='nav-user']}) cannot hit something elsewhere on the page. Pages expose
 * the component instead of copying its locators (the Page Component Model).
 */
public class NavBar {

    private final WebDriver driver;
    private final WebElement root;

    public NavBar(WebDriver driver, WebElement root) {
        this.driver = driver;
        this.root = root;
    }

    public String userName() {
        return root.findElement(By.cssSelector("[data-testid='nav-user']")).getText();
    }

    public LoginPage logout() {
        root.findElement(By.cssSelector("[data-testid='nav-logout']")).click();
        return new LoginPage(driver);
    }
}
