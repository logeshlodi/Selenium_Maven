package io.github.logeshlodi.selenium.classic.actions;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Hover over an element with {@code Actions.moveToElement} so a hidden part opens, then click a
 * link in it. Topic 5 (actions). {@code lesson05_actions/ActionsTest} hovers on the local practice site.
 *
 * <p>Checks that the caption shows only on hover and that its link led to its page.
 *
 * <p>Dec 2026: reliancedigital.in redesigned its menu ("MOBILES &amp; TABLETS" is gone). The
 * program now hovers over the first picture on {@code the-internet.herokuapp.com/hovers}
 * ({@code -Dclassic.live=true}), whose caption and "View profile" link show only while the mouse
 * is over it, or on its local copy ({@code site/classic/theinternet}, the default).
 */
public class MoveToElementExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/theinternet/hovers.html", "https://the-internet.herokuapp.com/hovers"));
            WebElement firstPicture = driver.findElement(By.xpath("(//div[@class='figure'])[1]"));
            // Link text is the text the user sees, so By.linkText finds the link only once it shows;
            // this XPath finds it while it is still hidden.
            WebElement hidden = firstPicture.findElement(By.xpath(".//a[normalize-space()='View profile']"));
            Classic.check(!hidden.isDisplayed(), "the caption is closed before hovering");

            // Actions: keyboard and mouse interactions. perform() builds and runs the chain.
            new Actions(driver).moveToElement(firstPicture).perform();
            WebElement caption = firstPicture.findElement(By.tagName("h5"));
            Classic.check(caption.isDisplayed() && hidden.isDisplayed(), "hovering opened the caption: " + caption.getText());
            Classic.checkEquals("name: user1", caption.getText(), "the caption of the first picture");

            hidden.click();
            System.out.println(driver.getCurrentUrl());
            Classic.check(driver.getCurrentUrl().endsWith("/users/1"), "the caption's link opened the profile page: " + driver.getCurrentUrl());
        } finally {
            driver.quit();
        }
    }
}
