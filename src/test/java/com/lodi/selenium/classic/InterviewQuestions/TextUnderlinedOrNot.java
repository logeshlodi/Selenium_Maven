package com.lodi.selenium.classic.InterviewQuestions;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

/**
 * Interview question: is a link underlined, before and after the mouse hovers over it? Reads
 * the CSS value {@code text-decoration}. Topics 3 (element state, CSS values) and 5 (actions).
 *
 * <p>Uses the Tamil language link on Google India's home page, as on the laptop.
 */
public class TextUnderlinedOrNot {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("https://www.google.co.in");

            WebElement tamil = driver.findElement(By.xpath("//a[contains(text(),'தமிழ்')]"));
            System.out.println("Before hovering: " + tamil.getCssValue("text-decoration"));

            new Actions(driver).moveToElement(tamil).perform();
            System.out.println("After hovering: " + tamil.getCssValue("text-decoration"));
        } finally {
            driver.quit();
        }
    }
}
