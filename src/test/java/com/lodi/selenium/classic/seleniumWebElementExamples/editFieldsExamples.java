package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Text fields: type, append and press Tab, read the current text, clear, and check whether a
 * field is enabled. Topic 12 (forms) and topic 3 (state).
 *
 * <p>Changed: {@code getAttribute("value")} became {@code getDomProperty("value")}, which reads
 * what the field holds now (the attribute is only the value the page started with). The e-mail is
 * an example address. Fixed: the laptop asked the label "Confirm that edit field is disabled"
 * whether it was enabled, and a label always is; the program now asks the field after the label.
 * Each step is checked. Runs on a local copy of the page by default ({@code site/classic/leafground}); {@code -Dclassic.live=true}
 * opens LeafGround, whose pages have changed since.
 */
public class editFieldsExamples {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/leafground/Edit.html", "http://www.leafground.com/pages/Edit.html"));

            WebElement email = driver.findElement(By.id("email"));
            email.sendKeys("learner@example.com");
            Classic.checkEquals("learner@example.com", email.getDomProperty("value"), "the e-mail was typed");

            WebElement appendText = driver.findElement(By.xpath("//input[contains(@value,'Append')]"));
            appendText.sendKeys("Text" + Keys.TAB);
            Classic.check(appendText.getDomProperty("value").endsWith("Text"), "the text was appended");

            WebElement getText = driver.findElement(By.xpath("//input[contains(@value,'TestLeaf')]"));
            System.out.println("Get the Text in Textbox : " + getText.getDomProperty("value"));
            Classic.checkEquals("TestLeaf", getText.getDomProperty("value"), "the default text");

            WebElement clearText = driver.findElement(By.xpath("//input[contains(@value,'Clear')]"));
            clearText.clear();
            Classic.checkEquals("", clearText.getDomProperty("value"), "the field was cleared");

            WebElement disabledText = driver.findElement(By.xpath("//label[starts-with(text(),'Confirm')]/following::input[1]"));
            System.out.println("Text Disable is : " + disabledText.isEnabled());
            Classic.check(!disabledText.isEnabled(), "the field after 'Confirm that edit field is disabled' is disabled");
        } finally {
            driver.quit();
        }
    }
}
