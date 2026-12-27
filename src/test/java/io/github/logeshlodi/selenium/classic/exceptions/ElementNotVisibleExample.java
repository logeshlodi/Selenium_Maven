package io.github.logeshlodi.selenium.classic.exceptions;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Exception: clicking a hidden element. Selenium 3 threw {@code ElementNotVisibleException};
 * Selenium 4 removed that class and throws {@code ElementNotInteractableException}. Topic 3
 * (element state: check {@code isDisplayed()} first, or wait for visibility, topic 4).
 *
 * <p>The page was a {@code HiddenField.html} in the laptop's Documents folder; it now ships in
 * {@code src/test/resources/site/classic}. The program checks that the exception is thrown; a
 * click that went through would stop it with "Check failed".
 */
public class ElementNotVisibleExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        boolean thrown = false;
        try {
            driver.get(Classic.localUrl("classic/HiddenField.html"));
            WebElement button = driver.findElement(By.id("buttonID"));
            System.out.println("isDisplayed: " + button.isDisplayed());
            button.click();
        } catch (ElementNotInteractableException e) {
            System.out.println("Thrown: " + e.getClass().getSimpleName());
            thrown = true;
        } finally {
            driver.quit();
        }
        Classic.check(thrown, "clicking a hidden button throws ElementNotInteractableException");
    }
}
