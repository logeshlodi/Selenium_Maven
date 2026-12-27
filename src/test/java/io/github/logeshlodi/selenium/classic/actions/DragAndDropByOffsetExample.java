package io.github.logeshlodi.selenium.classic.actions;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Drag an element by an offset with {@code Actions.dragAndDropBy}, on jQuery UI's demo (which
 * sits in an iframe, so the program switches into it first). Topic 5 (actions), and topic 6.
 *
 * <p>The offsets are relative to where the element is. The laptop version passed the element's
 * page position plus 30 and 70 as the offsets, which moves it much further than intended; now it
 * moves by 100 and 70 pixels, prints the position before and after, and checks that the element
 * moved by exactly that. {@code dragAndDropBy} already presses, moves and releases, so the extra
 * {@code release().build()} is not needed: {@code perform()} builds the chain itself.
 * Runs on a local copy of the demo by default ({@code site/classic/jqueryui}, plain JavaScript in
 * an iframe like jQuery UI's); {@code -Dclassic.live=true} opens jqueryui.com.
 */
public class DragAndDropByOffsetExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/jqueryui/draggable.html", "https://jqueryui.com/draggable/"));
            driver.switchTo().frame(0);
            WebElement target = driver.findElement(By.id("draggable"));
            Point before = target.getLocation();
            System.out.printf("Before: x %d, y %d%n", before.getX(), before.getY());
            new Actions(driver).dragAndDropBy(target, 100, 70).perform();
            Point after = target.getLocation();
            System.out.printf("After: x %d, y %d%n", after.getX(), after.getY());
            int movedX = after.getX() - before.getX();
            int movedY = after.getY() - before.getY();
            Classic.check(Math.abs(movedX - 100) <= 1 && Math.abs(movedY - 70) <= 1, "the element moved by 100, 70 (moved " + movedX + ", " + movedY + ")");
        } finally {
            driver.quit();
        }
    }
}
