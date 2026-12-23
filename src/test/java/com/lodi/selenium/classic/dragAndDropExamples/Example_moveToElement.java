package com.lodi.selenium.classic.dragAndDropExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

/**
 * Hover over a menu with {@code Actions.moveToElement} so its sub-menu opens, then click a
 * sub-menu link. Topic 5 (actions). Runs on a live shop site whose menu may have changed;
 * {@code t05_actions/ActionsTest} hovers on the local practice site.
 */
public class Example_moveToElement {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("https://www.reliancedigital.in/");

            WebElement goToMobile = driver.findElement(By.xpath("//*[.='MOBILES & TABLETS']"));

            // Actions: keyboard and mouse interactions. perform() builds and runs the chain.
            new Actions(driver).moveToElement(goToMobile).perform();

            driver.findElement(By.linkText("Mobile Accessories")).click();
            System.out.println(driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
