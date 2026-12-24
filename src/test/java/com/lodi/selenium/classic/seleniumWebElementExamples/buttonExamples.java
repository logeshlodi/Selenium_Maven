package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * What Selenium can read from a button: click it, its position ({@code getLocation}), its colour
 * ({@code getCssValue("background-color")}) and its size ({@code getSize}). Topic 3 (element
 * state). Selenium 4 also has {@code getRect()}, which gives position and size together.
 *
 * <p>Checks the button's colour and size against the page's own CSS, and that {@code getRect()}
 * agrees with {@code getLocation()} and {@code getSize()}. Runs on a local copy of the page by default ({@code site/classic/leafground}); {@code -Dclassic.live=true}
 * opens LeafGround, whose pages have changed since.
 */
public class buttonExamples {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/leafground/Button.html", "http://www.leafground.com/pages/Button.html"));

            // Click a button: it goes to the home page, and the "Buttons" picture there comes back
            driver.findElement(By.xpath("//*[contains(text(),'Go')]")).click();
            driver.findElement(By.xpath("//*[@alt='Buttons']")).click();
            Classic.check(driver.getTitle().contains("Buttons"), "the button went home and the picture link came back");

            // Position
            Point position = driver.findElement(By.id("position")).getLocation();
            System.out.printf("X Value is : %d  Y Value is : %d%n", position.getX(), position.getY());

            // Colour
            String color = driver.findElement(By.id("color")).getCssValue("background-color");
            System.out.println("Color of the Button : " + color);
            Classic.checkEquals("rgba(144, 238, 144, 1)", color, "the button's background colour");

            // Size
            WebElement buttonSize = driver.findElement(By.id("size"));
            Dimension size = buttonSize.getSize();
            System.out.printf("Height is : %d  Width is : %d%n", size.getHeight(), size.getWidth());
            Classic.checkEquals(new Dimension(150, 40), size, "the button's size");
            System.out.println("getRect(): " + buttonSize.getRect().getDimension() + " at " + buttonSize.getRect().getPoint());
            Classic.check(buttonSize.getRect().getDimension().equals(size)
                    && buttonSize.getRect().getPoint().equals(buttonSize.getLocation()), "getRect() = getLocation() + getSize()");
        } finally {
            driver.quit();
        }
    }
}
