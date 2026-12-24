package com.lodi.selenium.classic.dragAndDropExamples;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

import com.lodi.selenium.classic.Classic;

/**
 * Right-click with {@code Actions.contextClick}, pick an item from the page's own context menu,
 * and read the alert it opens. Topics 5 (actions) and 8 (alerts). The
 * {@code ./drivers/chromedriver.exe} path is gone: Selenium Manager finds the driver.
 *
 * <p>Checks the alert's text. Runs on a local copy of LetCode's context-menu page by default
 * ({@code site/classic/letcode}); {@code -Dclassic.live=true} opens play.letcode.in.
 */
public class RightClick {

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/letcode/contextmenu.html", "https://play.letcode.in/contextmenu"));
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            WebElement ele = driver.findElement(By.className("mat-list-item-content"));
            new Actions(driver).contextClick(ele).perform(); // right click
            driver.findElement(By.xpath("//button[.='Click me']")).click();
            Alert alt = driver.switchTo().alert();
            String text = alt.getText();
            System.out.println(text);
            alt.accept();
            Classic.check(text != null && !text.isBlank(), "the context menu item opened an alert: " + text);
        } finally {
            driver.quit();
        }
    }
}
