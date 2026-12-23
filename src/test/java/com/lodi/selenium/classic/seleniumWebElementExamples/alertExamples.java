package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Every kind of alert on LeafGround: accept a simple alert, dismiss a confirm box, type into a
 * prompt, read a multi-line alert, and close a "sweet alert", which is part of the page (an HTML
 * dialog), not a browser alert, so it is clicked like any element. Topic 8 (alerts).
 * {@code t08_alerts/AlertsTest} waits with {@code ExpectedConditions.alertIsPresent()} first.
 */
public class alertExamples {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("http://www.leafground.com/pages/Alert.html");

            driver.findElement(By.xpath("//*[text()='Alert Box']")).click();
            Alert acceptAlert = driver.switchTo().alert();
            acceptAlert.accept();

            driver.findElement(By.xpath("//*[text()='Confirm Box']")).click();
            Alert dismissAlert = driver.switchTo().alert();
            dismissAlert.dismiss();

            driver.findElement(By.xpath("//*[text()='Prompt Box']")).click();
            Alert enterPromptAlert = driver.switchTo().alert();
            enterPromptAlert.sendKeys("Hi");
            enterPromptAlert.accept();

            driver.findElement(By.xpath("//*[text()='Line Breaks?']")).click();
            Alert lineBreak = driver.switchTo().alert();
            System.out.println(lineBreak.getText());
            lineBreak.accept();

            driver.findElement(By.xpath("//*[text()='Sweet Alert']")).click();
            driver.findElement(By.xpath("//*[text()='OK']")).click();
        } finally {
            driver.quit();
        }
    }
}
