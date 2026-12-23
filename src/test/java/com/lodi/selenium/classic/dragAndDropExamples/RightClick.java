package com.lodi.selenium.classic.dragAndDropExamples;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

/**
 * Right-click with {@code Actions.contextClick}, pick an item from the page's own context menu,
 * and read the alert it opens. Topics 5 (actions) and 8 (alerts). The
 * {@code ./drivers/chromedriver.exe} path is gone: Selenium Manager finds the driver.
 */
public class RightClick {

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver();
        try {
            driver.get("https://play.letcode.in/contextmenu");
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

            WebElement ele = driver.findElement(By.className("mat-list-item-content"));
            new Actions(driver).contextClick(ele).perform(); // right click
            driver.findElement(By.xpath("//button[.='Click me']")).click();

            Alert alt = driver.switchTo().alert();
            System.out.println(alt.getText());
            alt.accept();
        } finally {
            driver.quit();
        }
    }
}
