package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * What Selenium can read from a button: click it, its position ({@code getLocation}), its colour
 * ({@code getCssValue("background-color")}) and its size ({@code getSize}). Topic 3 (element
 * state). Selenium 4 also has {@code getRect()}, which gives position and size together.
 */
public class buttonExamples {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("http://www.leafground.com/pages/Button.html");

            // Click a button
            driver.findElement(By.xpath("//*[contains(text(),'Go')]")).click();
            driver.findElement(By.xpath("//*[@alt='Buttons']")).click();

            // Position
            Point position = driver.findElement(By.id("position")).getLocation();
            System.out.printf("X Value is : %d  Y Value is : %d%n", position.getX(), position.getY());

            // Colour
            String color = driver.findElement(By.id("color")).getCssValue("background-color");
            System.out.println("Color of the Button : " + color);

            // Size
            WebElement buttonSize = driver.findElement(By.id("size"));
            Dimension size = buttonSize.getSize();
            System.out.printf("Height is : %d  Width is : %d%n", size.getHeight(), size.getWidth());
            System.out.println("getRect(): " + buttonSize.getRect().getDimension() + " at " + buttonSize.getRect().getPoint());
        } finally {
            driver.quit();
        }
    }
}
