package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Radio buttons: click one, read which of a group is selected ({@code isSelected}), and click by
 * name. Topic 12 (forms). The absolute-style XPaths are the laptop's; the roadmap explains why
 * short locators (id, name, label text) last longer.
 */
public class radioButtonExampes {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("http://www.leafground.com/pages/radio.html");

            driver.findElement(By.id("yes")).click();

            WebElement button1 = driver.findElement(By.xpath("//*[@id='contentblock']/section/div[2]/div/div/label[2]/input"));
            WebElement button2 = driver.findElement(By.xpath("//*[@id='contentblock']/section/div[2]/div/div/label[3]/input"));
            System.out.println("First Radio Button is Selected : " + button1.isSelected());
            System.out.println("Second Radio Button is Selected : " + button2.isSelected());

            driver.findElement(By.name("age")).click();
        } finally {
            driver.quit();
        }
    }
}
