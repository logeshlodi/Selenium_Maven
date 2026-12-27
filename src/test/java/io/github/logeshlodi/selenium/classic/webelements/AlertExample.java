package io.github.logeshlodi.selenium.classic.webelements;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Every kind of alert: accept a simple alert, dismiss a confirm box, type into a prompt, read a
 * multi-line alert, and close a modal window, which is part of the page (an HTML dialog like
 * LeafGround's old "sweet alert"), not a browser alert, so it is clicked like any element.
 * Topic 8 (alerts). {@code lesson08_alerts/AlertsTest} waits with
 * {@code ExpectedConditions.alertIsPresent()} first, as this program does now too.
 *
 * <p>Each step is checked: the alert texts, what the page says after the confirm and the prompt,
 * and that the modal window closed.
 *
 * <p>Dec 2026: LeafGround's old {@code pages/Alert.html} is gone, and the alerts on its new page
 * come from the server with texts that change. The program now uses
 * {@code the-internet.herokuapp.com/javascript_alerts} for the three browser alerts and
 * {@code the-internet.herokuapp.com/entry_ad} for the modal window ({@code -Dclassic.live=true}),
 * or their local copies in {@code site/classic/theinternet} (the default). That site has no
 * multi-line alert, so the program opens one itself with JavaScript, which also shows how.
 */
public class AlertExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            driver.get(Classic.page("classic/theinternet/javascript_alerts.html", "https://the-internet.herokuapp.com/javascript_alerts"));

            driver.findElement(By.xpath("//button[text()='Click for JS Alert']")).click();
            Alert acceptAlert = wait.until(ExpectedConditions.alertIsPresent());
            Classic.checkEquals("I am a JS Alert", acceptAlert.getText(), "the simple alert's text");
            acceptAlert.accept();
            Classic.checkEquals("You successfully clicked an alert", driver.findElement(By.id("result")).getText(), "accept() closed the alert");

            driver.findElement(By.xpath("//button[text()='Click for JS Confirm']")).click();
            Alert dismissAlert = wait.until(ExpectedConditions.alertIsPresent());
            dismissAlert.dismiss();
            Classic.checkEquals("You clicked: Cancel", driver.findElement(By.id("result")).getText(), "dismiss() pressed Cancel");

            driver.findElement(By.xpath("//button[text()='Click for JS Prompt']")).click();
            Alert enterPromptAlert = wait.until(ExpectedConditions.alertIsPresent());
            enterPromptAlert.sendKeys("Hi");
            enterPromptAlert.accept();
            Classic.checkEquals("You entered: Hi", driver.findElement(By.id("result")).getText(), "the prompt received 'Hi'");

            // A multi-line alert. setTimeout lets executeScript return before the alert blocks the page.
            ((JavascriptExecutor) driver).executeScript("setTimeout(() => alert('First line\\nSecond line'), 0);");
            Alert lineBreak = wait.until(ExpectedConditions.alertIsPresent());
            String text = lineBreak.getText();
            System.out.println(text);
            lineBreak.accept();
            Classic.check(text.contains("\n"), "the alert text has a line break");

            // A modal window in the page: not an alert, so find it and click its Close
            driver.get(Classic.page("classic/theinternet/entry_ad.html", "https://the-internet.herokuapp.com/entry_ad"));
            WebElement modal = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("modal")));
            System.out.println("Modal window : " + modal.findElement(By.tagName("h3")).getText());
            // The window grows in with an animation, so a click right away can miss "Close":
            // try again until the window is gone
            By close = By.xpath("//div[@id='modal']//div[@class='modal-footer']/p[text()='Close']");
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .ignoring(ElementClickInterceptedException.class)
                    .ignoring(ElementNotInteractableException.class)
                    .until(webDriver -> {
                if (!modal.isDisplayed()) {
                    return true;
                }
                webDriver.findElement(close).click();
                return !modal.isDisplayed();
            });
            Classic.check(!modal.isDisplayed(), "Close closed the modal window");
        } finally {
            driver.quit();
        }
    }
}
