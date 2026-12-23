package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Radio buttons: click one, read which of a group is selected ({@code isSelected}), and click by
 * name. Topic 12 (forms). The absolute-style XPaths are the laptop's; the roadmap explains why
 * short locators (id, name, label text) last longer.
 *
 * <p>Checks which buttons are selected after each step. Runs on a local copy of the page by default ({@code site/classic/leafground}); {@code -Dclassic.live=true}
 * opens LeafGround, whose pages have changed since.
 */
public class radioButtonExampes {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/leafground/radio.html", "http://www.leafground.com/pages/radio.html"));

            driver.findElement(By.id("yes")).click();
            Classic.check(driver.findElement(By.id("yes")).isSelected(), "'Yes' is selected after the click");

            WebElement button1 = driver.findElement(By.xpath("//*[@id='contentblock']/section/div[2]/div/div/label[2]/input"));
            WebElement button2 = driver.findElement(By.xpath("//*[@id='contentblock']/section/div[2]/div/div/label[3]/input"));
            System.out.println("First Radio Button is Selected : " + button1.isSelected());
            System.out.println("Second Radio Button is Selected : " + button2.isSelected());
            Classic.check(button1.isSelected() != button2.isSelected(), "exactly one of the two is selected by default");

            WebElement age = driver.findElement(By.name("age"));
            age.click();
            Classic.check(age.isSelected(), "the first age group is selected after the click");
        } finally {
            driver.quit();
        }
    }
}
