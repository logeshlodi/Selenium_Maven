package com.lodi.selenium.classic.dragAndDropExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

/**
 * Drag and drop built from small steps: {@code clickAndHold}, {@code moveToElement},
 * {@code release}. Topic 5 (actions); the same chain {@code t05_actions/ActionsTest} uses.
 * Compare {@link droppableExample_dragAndDrop}, the one-call way.
 */
public class droppableExample_clickAndHold {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("https://jqueryui.com/droppable/");

            driver.switchTo().frame(0);

            WebElement from = driver.findElement(By.id("draggable"));
            WebElement to = driver.findElement(By.id("droppable"));

            new Actions(driver).clickAndHold(from).moveToElement(to).release(to).perform();
            // Also works: .clickAndHold(from).moveToElement(to).release().perform()
            // build() is optional: perform() builds the chain itself.

            System.out.println("Drop target says: " + to.getText());
        } finally {
            driver.quit();
        }
    }
}
