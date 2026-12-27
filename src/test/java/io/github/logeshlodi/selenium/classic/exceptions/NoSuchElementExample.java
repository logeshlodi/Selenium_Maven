package io.github.logeshlodi.selenium.classic.exceptions;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Exception: {@code NoSuchElementException}, from a locator that matches nothing (Google's
 * search box is named {@code q}, not {@code qb}). Topic 2 (locators); {@code findElements}
 * returns an empty list instead of throwing. Topic 4: a wait gives a slow element time to appear.
 *
 * <p>Checks that {@code findElements} finds nothing and that {@code findElement} throws. Runs on
 * a local copy of Google's search page by default; {@code -Dclassic.live=true} opens Google.
 */
public class NoSuchElementExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        boolean thrown = false;
        try {
            driver.navigate().to(Classic.page("classic/google/index.html", "https://www.google.co.in"));
            int found = driver.findElements(By.name("qb")).size();
            System.out.println("findElements finds: " + found);
            Classic.checkEquals(0, found, "findElements returns an empty list");
            driver.findElement(By.name("qb")).sendKeys("Agni" + Keys.ENTER);
        } catch (NoSuchElementException e) {
            System.out.println("Thrown: " + e.getClass().getSimpleName());
            thrown = true;
        } finally {
            driver.quit();
        }
        Classic.check(thrown, "findElement throws NoSuchElementException");
    }
}
