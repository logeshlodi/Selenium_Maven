package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Every kind of alert on LeafGround: accept a simple alert, dismiss a confirm box, type into a
 * prompt, read a multi-line alert, and close a "sweet alert", which is part of the page (an HTML
 * dialog), not a browser alert, so it is clicked like any element. Topic 8 (alerts).
 * {@code t08_alerts/AlertsTest} waits with {@code ExpectedConditions.alertIsPresent()} first.
 *
 * <p>Each step is checked: the alert texts, what the page says after the confirm and the prompt,
 * and that the sweet alert closed. Runs on a local copy of the page by default ({@code site/classic/leafground}); {@code -Dclassic.live=true}
 * opens LeafGround, whose pages have changed since.
 */
public class alertExamples {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/leafground/Alert.html", "http://www.leafground.com/pages/Alert.html"));

            driver.findElement(By.xpath("//*[text()='Alert Box']")).click();
            Alert acceptAlert = driver.switchTo().alert();
            Classic.checkEquals("I am an alert box!", acceptAlert.getText(), "the simple alert's text");
            acceptAlert.accept();

            driver.findElement(By.xpath("//*[text()='Confirm Box']")).click();
            Alert dismissAlert = driver.switchTo().alert();
            dismissAlert.dismiss();
            Classic.checkEquals("You pressed Cancel!", driver.findElement(By.id("result")).getText(), "dismiss() pressed Cancel");

            driver.findElement(By.xpath("//*[text()='Prompt Box']")).click();
            Alert enterPromptAlert = driver.switchTo().alert();
            enterPromptAlert.sendKeys("Hi");
            enterPromptAlert.accept();
            Classic.check(driver.findElement(By.id("result1")).getText().contains("learning at Hi"), "the prompt received 'Hi'");

            driver.findElement(By.xpath("//*[text()='Line Breaks?']")).click();
            Alert lineBreak = driver.switchTo().alert();
            String text = lineBreak.getText();
            System.out.println(text);
            lineBreak.accept();
            Classic.check(text.contains("\n"), "the alert text has a line break");

            driver.findElement(By.xpath("//*[text()='Sweet Alert']")).click();
            driver.findElement(By.xpath("//*[text()='OK']")).click();
            Classic.check(!driver.findElement(By.id("sweet")).isDisplayed(), "OK closed the sweet alert");
        } finally {
            driver.quit();
        }
    }
}
