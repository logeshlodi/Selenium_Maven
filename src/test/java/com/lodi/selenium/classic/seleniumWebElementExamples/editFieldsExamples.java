package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Text fields: type, append and press Tab, read the current text, clear, and check whether a
 * field is enabled. Topic 12 (forms) and topic 3 (state).
 *
 * <p>Changed: {@code getAttribute("value")} became {@code getDomProperty("value")}, which reads
 * what the field holds now (the attribute is only the value the page started with). The e-mail is
 * an example address.
 */
public class editFieldsExamples {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("http://www.leafground.com/pages/Edit.html");

            driver.findElement(By.id("email")).sendKeys("learner@example.com");

            WebElement appendText = driver.findElement(By.xpath("//input[contains(@value,'Append')]"));
            appendText.sendKeys("Text" + Keys.TAB);

            WebElement getText = driver.findElement(By.xpath("//input[contains(@value,'TestLeaf')]"));
            System.out.println("Get the Text in Textbox : " + getText.getDomProperty("value"));

            driver.findElement(By.xpath("//input[contains(@value,'Clear')]")).clear();

            WebElement disabledText = driver.findElement(By.xpath("//label[starts-with(text(),'Confirm')]"));
            System.out.println("Text Disable is : " + disabledText.isEnabled());
        } finally {
            driver.quit();
        }
    }
}
