package io.github.logeshlodi.selenium.classic.actions;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Right-click with {@code Actions.contextClick} and read the alert the page opens for it.
 * Topics 5 (actions) and 8 (alerts). The {@code ./drivers/chromedriver.exe} path is gone:
 * Selenium Manager finds the driver.
 *
 * <p>Checks the alert's text.
 *
 * <p>Dec 2026: {@code play.letcode.in} no longer exists (its name does not resolve), and the
 * context menu with a "Click me" item went with it. The program now right-clicks the box on
 * {@code the-internet.herokuapp.com/context_menu} ({@code -Dclassic.live=true}), which answers
 * with an alert, or on its local copy ({@code site/classic/theinternet}, the default).
 */
public class RightClickExample {

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/theinternet/context_menu.html", "https://the-internet.herokuapp.com/context_menu"));
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            WebElement hotSpot = driver.findElement(By.id("hot-spot"));
            new Actions(driver).contextClick(hotSpot).perform(); // right click
            Alert alert = new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.alertIsPresent());
            String text = alert.getText();
            System.out.println(text);
            alert.accept();
            Classic.checkEquals("You selected a context menu", text, "the right-click opened the page's alert");
        } finally {
            driver.quit();
        }
    }
}
