package io.github.logeshlodi.selenium.classic.actions;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Drag and drop built from small steps: {@code clickAndHold}, {@code moveToElement},
 * {@code release}. Topic 5 (actions); the same chain {@code lesson05_actions/ActionsTest} uses.
 * Compare {@link DragAndDropExample}, the one-call way.
 *
 * <p>Checks that the drop target says "Dropped!". Runs on a local copy of the demo by default ({@code site/classic/jqueryui}, plain JavaScript in
 * an iframe like jQuery UI's); {@code -Dclassic.live=true} opens jqueryui.com.
 */
public class ClickAndHoldDropExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/jqueryui/droppable.html", "https://jqueryui.com/droppable/"));
            driver.switchTo().frame(0);
            WebElement from = driver.findElement(By.id("draggable"));
            WebElement to = driver.findElement(By.id("droppable"));
            new Actions(driver).clickAndHold(from).moveToElement(to).release(to).perform();
            // Also works: .clickAndHold(from).moveToElement(to).release().perform()
            // build() is optional: perform() builds the chain itself.
            System.out.println("Drop target says: " + to.getText());
            Classic.check(to.getText().contains("Dropped!"), "the drop target says 'Dropped!'");
        } finally {
            driver.quit();
        }
    }
}
