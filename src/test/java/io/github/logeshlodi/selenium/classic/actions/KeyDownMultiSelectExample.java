package io.github.logeshlodi.selenium.classic.actions;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Select several items with Control held down: {@code keyDown(Keys.CONTROL)}, clicks,
 * {@code keyUp}. Topic 5 (actions). Added {@code keyUp}, so the key is not left pressed for the
 * next action. On a Mac, use {@code Keys.COMMAND}.
 *
 * <p>Checks that the four clicked items are selected. Runs on a local copy of the demo by default ({@code site/classic/jqueryui}, plain JavaScript in
 * an iframe like jQuery UI's); {@code -Dclassic.live=true} opens jqueryui.com.
 */
public class KeyDownMultiSelectExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/jqueryui/selectable.html", "https://jqueryui.com/selectable/"));
            driver.switchTo().frame(0);
            List<WebElement> selectableList = driver.findElements(By.xpath("//ol[@id='selectable']/li"));
            System.out.println("No of Selectable : " + selectableList.size());
            new Actions(driver).keyDown(Keys.CONTROL)
                    .click(selectableList.get(0))
                    .click(selectableList.get(1))
                    .click(selectableList.get(2))
                    .click(selectableList.get(6))
                    .keyUp(Keys.CONTROL)
                    .perform();
            int selected = driver.findElements(By.cssSelector("#selectable .ui-selected")).size();
            System.out.println("Selected: " + selected);
            Classic.checkEquals(4, selected, "Control + click selected four items");
        } finally {
            driver.quit();
        }
    }
}
