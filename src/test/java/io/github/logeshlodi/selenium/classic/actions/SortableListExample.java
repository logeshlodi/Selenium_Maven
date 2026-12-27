package io.github.logeshlodi.selenium.classic.actions;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Reorder a sortable list: hold item 2, move it over item 1, release. Topic 5 (actions).
 * Added the {@code release()}, without which the item stays "in the hand".
 *
 * <p>Checks that item 2 is now first. Runs on a local copy of the demo by default ({@code site/classic/jqueryui}, plain JavaScript in
 * an iframe like jQuery UI's); {@code -Dclassic.live=true} opens jqueryui.com.
 */
public class SortableListExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/jqueryui/sortable.html", "https://jqueryui.com/sortable/"));
            driver.switchTo().frame(0);
            List<WebElement> sortableList = driver.findElements(By.xpath("//ul[@id='sortable']/li"));
            System.out.println("No of Sortable : " + sortableList.size());
            String second = sortableList.get(1).getText();
            new Actions(driver).clickAndHold(sortableList.get(1))
                    .moveToElement(sortableList.get(0))
                    .release()
                    .perform();
            List<WebElement> after = driver.findElements(By.xpath("//ul[@id='sortable']/li"));
            after.forEach(item -> System.out.println(item.getText()));
            Classic.checkEquals(second, after.get(0).getText(), "the second item moved to the top");
        } finally {
            driver.quit();
        }
    }
}
