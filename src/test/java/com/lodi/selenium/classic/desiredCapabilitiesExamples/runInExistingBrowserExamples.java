package com.lodi.selenium.classic.desiredCapabilitiesExamples;

import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import com.lodi.selenium.classic.Classic;

/**
 * Attach Selenium to a Chrome that is already running, through Chrome's debugging port, and
 * print the session's capabilities. Topic 1 (browser options) and topic 3 for the fields.
 *
 * <p>Two ways to run it:
 * <ul>
 *   <li>With your own Chrome (the laptop way): start Chrome yourself first, with a separate
 *       profile folder,
 *       <pre>
 *       chrome --remote-debugging-port=9222 --user-data-dir=/tmp/chrome-debug
 *       </pre>
 *       then run this program with {@code -Ddebugger.address=localhost:9222}. The browser is left
 *       open at the end, as on the laptop, because it is your own Chrome.</li>
 *   <li>Without {@code -Ddebugger.address} (the default, and what CI runs): the program first
 *       starts a Chrome with a debugging port itself, as the "already running" browser, attaches a
 *       second driver to it, and checks that what the second driver typed shows in the first one,
 *       so both really drive the same browser. Both are closed at the end.</li>
 * </ul>
 *
 * <p>Fixed while modernizing: on the laptop the options were built but not passed to
 * {@code new ChromeDriver()}, so a new browser always started. The {@code Capabilities}
 * interface (not {@code DesiredCapabilities}) reads what the session got. {@code getAttribute}
 * became {@code getDomProperty("value")}, and the e-mail is an example address. The edit page is
 * a local copy of LeafGround's by default; {@code -Dclassic.live=true} opens LeafGround.
 */
public class runInExistingBrowserExamples {

    public static void main(String[] args) {
        String address = System.getProperty("debugger.address");
        ChromeDriver running = null;
        if (address == null || address.isBlank()) {
            // Stand-in for the Chrome you would have started yourself
            int port = Classic.freePort();
            ChromeOptions first = Classic.chromeOptions();
            first.addArguments("--remote-debugging-port=" + port);
            running = new ChromeDriver(first);
            address = "127.0.0.1:" + port;
            System.out.println("Started a Chrome with its debugging port at " + address);
        }

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("debuggerAddress", address);
        ChromeDriver driver = new ChromeDriver(options);
        try {
            // The Capabilities interface is used, not DesiredCapabilities
            Capabilities capabilities = driver.getCapabilities();
            Map<String, Object> map = capabilities.asMap();
            map.forEach((key, value) -> System.out.println("Key " + key + " Value " + value));

            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/leafground/Edit.html", "http://www.leafground.com/pages/Edit.html"));

            WebElement email = driver.findElement(By.id("email"));
            email.sendKeys("learner@example.com");
            WebElement appendText = driver.findElement(By.xpath("//input[contains(@value,'Append')]"));
            appendText.sendKeys("Text" + Keys.TAB);
            WebElement getText = driver.findElement(By.xpath("//input[contains(@value,'TestLeaf')]"));
            System.out.println("Get the Text in Textbox : " + getText.getDomProperty("value"));
            WebElement clearText = driver.findElement(By.xpath("//input[contains(@value,'Clear')]"));
            clearText.clear();
            WebElement disabledText = driver.findElement(By.xpath("//label[starts-with(text(),'Confirm')]/following::input[1]"));
            System.out.println("Text Disable is : " + disabledText.isEnabled());

            if (running != null) {
                String seenByFirst = running.findElement(By.id("email")).getDomProperty("value");
                Classic.checkEquals("learner@example.com", seenByFirst,
                        "the e-mail typed by the attached driver shows in the already running Chrome");
            }
        } finally {
            if (running != null) {
                // Our own stand-in browser: close it. Your own Chrome is left open, as on the laptop.
                try {
                    driver.quit();
                } finally {
                    running.quit();
                }
            }
        }
    }
}
