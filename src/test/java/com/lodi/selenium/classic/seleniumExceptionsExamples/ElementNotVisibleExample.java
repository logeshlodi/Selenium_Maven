package com.lodi.selenium.classic.seleniumExceptionsExamples;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Exception: clicking a hidden element. Selenium 3 threw {@code ElementNotVisibleException};
 * Selenium 4 removed that class and throws {@code ElementNotInteractableException}. Topic 3
 * (element state: check {@code isDisplayed()} first, or wait for visibility, topic 4).
 *
 * <p>The page was a {@code HiddenField.html} on the laptop's Documents folder; it now ships in
 * {@code src/test/resources/classic}. The program catches the exception and prints its name.
 */
public class ElementNotVisibleExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get(Classic.localPage("HiddenField.html"));

            WebElement button = driver.findElement(By.id("buttonID"));
            System.out.println("isDisplayed: " + button.isDisplayed());
            button.click();
        } catch (WebDriverException e) {
            System.out.println("Thrown: " + e.getClass().getSimpleName());
        } finally {
            driver.quit();
        }
    }
}
