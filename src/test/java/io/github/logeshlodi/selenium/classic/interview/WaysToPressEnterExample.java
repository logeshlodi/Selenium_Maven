package io.github.logeshlodi.selenium.classic.interview;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;
import io.github.logeshlodi.selenium.classic.NeedsDesktop;

/**
 * Different ways to press Enter in a search box. Topics 5 (keyboard) and 12 (forms).
 *
 * <ol>
 *   <li>{@code sendKeys("Theni" + Keys.ENTER)}: the usual way.</li>
 *   <li>{@code sendKeys("Theni\n")}: a newline also presses Enter.</li>
 *   <li>{@code submit()}: submits the form the field is in (only works inside a {@code <form>}).</li>
 *   <li>{@code java.awt.Robot}: presses the real key on the operating system; the browser window
 *       must be visible and have the focus, so it does not work headless.</li>
 * </ol>
 * On the laptop the methods were commented in and out; here the argument picks one
 * ({@code -Dexec.args=3} runs method 3), and with no argument all four run one after the other,
 * each checked by the title of the results page. Method 4 is skipped, with a message, when there
 * is no desktop. Runs against a local copy of Google by default; {@code -Dclassic.live=true}
 * opens Google itself.
 */
@NeedsDesktop("method 4 presses Enter with java.awt.Robot")
public class WaysToPressEnterExample {

    public static void main(String[] args) throws AWTException {
        List<Integer> methods = args.length > 0 ? List.of(Integer.parseInt(args[0])) : List.of(1, 2, 3, 4);
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            for (int method : methods) {
                if (method == 4 && !Classic.desktop("method 4 (Robot presses Enter)")) {
                    continue;
                }
                driver.get(Classic.page("classic/google/index.html", "https://www.google.co.in"));
                WebElement searchBox = driver.findElement(By.name("q"));
                switch (method) {
                    case 1 -> searchBox.sendKeys("Theni" + Keys.ENTER);
                    case 2 -> searchBox.sendKeys("Theni\n");
                    case 3 -> {
                        searchBox.sendKeys("Theni");
                        searchBox.submit();
                    }
                    default -> {
                        searchBox.sendKeys("Theni");
                        Robot robot = new Robot();
                        robot.keyPress(KeyEvent.VK_ENTER);
                        robot.keyRelease(KeyEvent.VK_ENTER);
                    }
                }
                new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.titleContains("Theni"));
                System.out.println("Method " + method + ": " + driver.getTitle());
                Classic.check(driver.getTitle().contains("Theni"), "method " + method + " pressed Enter and searched");
            }
        } finally {
            driver.quit();
        }
    }
}
