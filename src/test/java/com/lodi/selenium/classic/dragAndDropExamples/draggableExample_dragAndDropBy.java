package com.lodi.selenium.classic.dragAndDropExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

/**
 * Drag an element by an offset with {@code Actions.dragAndDropBy}, on jQuery UI's demo (which
 * sits in an iframe, so the program switches into it first). Topic 5 (actions), and topic 6.
 *
 * <p>The offsets are relative to where the element is. The laptop version passed the element's
 * page position plus 30 and 70 as the offsets, which moves it much further than intended; now it
 * moves by 100 and 70 pixels and prints the position before and after. {@code dragAndDropBy}
 * already presses, moves and releases, so the extra {@code release().build()} is not needed:
 * {@code perform()} builds the chain itself.
 */
public class draggableExample_dragAndDropBy {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("https://jqueryui.com/draggable/");

            driver.switchTo().frame(0);

            WebElement target = driver.findElement(By.id("draggable"));
            Point before = target.getLocation();
            System.out.printf("Before: x %d, y %d%n", before.getX(), before.getY());

            new Actions(driver).dragAndDropBy(target, 100, 70).perform();

            Point after = target.getLocation();
            System.out.printf("After: x %d, y %d%n", after.getX(), after.getY());
        } finally {
            driver.quit();
        }
    }
}
