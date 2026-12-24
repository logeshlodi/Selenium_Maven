package com.lodi.selenium.classic.dragAndDropExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

import com.lodi.selenium.classic.Classic;

/**
 * Drag and drop in one call: {@code Actions.dragAndDrop(from, to)}. Topic 5 (actions).
 * Compare {@link droppableExample_clickAndHold}. {@code dragAndDrop} already releases the mouse,
 * so the extra {@code release().build()} from the laptop version is not needed.
 *
 * <p>Checks that the drop target says "Dropped!". Runs on a local copy of the demo by default ({@code site/classic/jqueryui}, plain JavaScript in
 * an iframe like jQuery UI's); {@code -Dclassic.live=true} opens jqueryui.com.
 */
public class droppableExample_dragAndDrop {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/jqueryui/droppable.html", "https://jqueryui.com/droppable/"));
            driver.switchTo().frame(0);
            WebElement from = driver.findElement(By.id("draggable"));
            WebElement to = driver.findElement(By.id("droppable"));
            new Actions(driver).dragAndDrop(from, to).perform();
            System.out.println("Drop target says: " + to.getText());
            Classic.check(to.getText().contains("Dropped!"), "the drop target says 'Dropped!'");
        } finally {
            driver.quit();
        }
    }
}
