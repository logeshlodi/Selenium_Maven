package com.lodi.selenium.classic.dragAndDropExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

import com.lodi.selenium.classic.Classic;

/**
 * Hover over a menu with {@code Actions.moveToElement} so its sub-menu opens, then click a
 * sub-menu link. Topic 5 (actions). {@code t05_actions/ActionsTest} hovers on the local practice site.
 *
 * <p>Checks that the sub-menu opened only on hover and that the link led to its page. Runs on a
 * local copy of the shop's menu by default ({@code site/classic/reliance}); {@code -Dclassic.live=true}
 * opens reliancedigital.in, whose menu may have changed.
 */
public class Example_moveToElement {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/reliance/index.html", "https://www.reliancedigital.in/"));
            WebElement goToMobile = driver.findElement(By.xpath("//*[.='MOBILES & TABLETS']"));
            // Link text is the text the user sees, so By.linkText finds the link only once it shows;
            // this XPath finds it while it is still hidden.
            WebElement hidden = driver.findElement(By.xpath("//a[normalize-space()='Mobile Accessories']"));
            Classic.check(Classic.live() || !hidden.isDisplayed(), "the sub-menu is closed before hovering");

            // Actions: keyboard and mouse interactions. perform() builds and runs the chain.
            new Actions(driver).moveToElement(goToMobile).perform();
            WebElement accessories = driver.findElement(By.linkText("Mobile Accessories"));
            Classic.check(accessories.isDisplayed(), "hovering opened the sub-menu");

            accessories.click();
            System.out.println(driver.getTitle());
            Classic.check(driver.getTitle().contains("Mobile Accessories"), "the sub-menu link opened its page");
        } finally {
            driver.quit();
        }
    }
}
