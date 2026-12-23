package com.lodi.selenium.classic.desiredCapabilitiesExamples;

import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Attach Selenium to a Chrome that is already running, through Chrome's debugging port, and
 * print the session's capabilities. Topic 1 (browser options) and topic 3 for the fields.
 *
 * <p>Start Chrome yourself first, with a separate profile folder:
 * <pre>
 * chrome --remote-debugging-port=9222 --user-data-dir=/tmp/chrome-debug
 * </pre>
 * then run this program (another port: {@code -Ddebugger.address=localhost:55488}). Without a
 * {@code debuggerAddress}, Selenium simply starts a new Chrome.
 *
 * <p>Fixed while modernizing: on the laptop the options were built but not passed to
 * {@code new ChromeDriver()}, so a new browser always started. The {@code Capabilities}
 * interface (not {@code DesiredCapabilities}) reads what the session got. {@code getAttribute}
 * became {@code getDomProperty("value")}, and the e-mail is an example address. The browser is
 * left open at the end, as on the laptop, because it is your own Chrome.
 */
public class runInExistingBrowserExamples {

    public static void main(String[] args) {
        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("debuggerAddress", System.getProperty("debugger.address", "localhost:9222"));

        ChromeDriver driver = new ChromeDriver(options);

        // The Capabilities interface is used, not DesiredCapabilities
        Capabilities capabilities = driver.getCapabilities();
        Map<String, Object> map = capabilities.asMap();
        map.forEach((key, value) -> System.out.println("Key " + key + " Value " + value));

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get("http://www.leafground.com/pages/Edit.html");

        WebElement email = driver.findElement(By.id("email"));
        email.sendKeys("learner@example.com");

        WebElement appendText = driver.findElement(By.xpath("//input[contains(@value,'Append')]"));
        appendText.sendKeys("Text" + Keys.TAB);

        WebElement getText = driver.findElement(By.xpath("//input[contains(@value,'TestLeaf')]"));
        System.out.println("Get the Text in Textbox : " + getText.getDomProperty("value"));

        WebElement clearText = driver.findElement(By.xpath("//input[contains(@value,'Clear')]"));
        clearText.clear();

        WebElement disabledText = driver.findElement(By.xpath("//label[starts-with(text(),'Confirm')]"));
        System.out.println("Text Disable is : " + disabledText.isEnabled());

        // driver.quit() would close your own Chrome, so it is left out on purpose.
    }
}
