package com.lodi.selenium.classic.seleniumExceptionsExamples;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Exception: {@code NoSuchElementException}, from a locator that matches nothing (Google's
 * search box is named {@code q}, not {@code qb}). Topic 2 (locators); {@code findElements}
 * returns an empty list instead of throwing. Topic 4: a wait gives a slow element time to appear.
 */
public class NoSuchElementExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.navigate().to("https://www.google.co.in");
            System.out.println("findElements finds: " + driver.findElements(By.name("qb")).size());
            driver.findElement(By.name("qb")).sendKeys("Agni" + Keys.ENTER);
        } catch (NoSuchElementException e) {
            System.out.println("Thrown: " + e.getClass().getSimpleName());
        } finally {
            driver.quit();
        }
    }
}
