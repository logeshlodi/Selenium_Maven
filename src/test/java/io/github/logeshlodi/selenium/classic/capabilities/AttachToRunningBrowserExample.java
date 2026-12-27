package io.github.logeshlodi.selenium.classic.capabilities;

import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import io.github.logeshlodi.selenium.classic.Classic;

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
 * became {@code getDomProperty("value")}, and the e-mail is an example address.
 *
 * <p>Dec 2026: LeafGround's old edit page is gone; the program now fills
 * {@code www.leafground.com/input.xhtml} ({@code -Dclassic.live=true}) or its local copy
 * {@code site/classic/leafground/input.html} (the default), finding each field from its heading.
 */
public class AttachToRunningBrowserExample {

    /** The first field after the {@code <h5>} heading that starts with the given words. */
    static By fieldAfter(String heading) {
        return By.xpath("//h5[starts-with(normalize-space(),'" + heading + "')]/following::input[1]");
    }

    public static void main(String[] args) {
        String address = System.getProperty("debugger.address");
        ChromeDriver running = null;
        if (address == null || address.isBlank()) {
            // Stand-in for the Chrome you would have started yourself
            int port = Classic.freePort();
            ChromeOptions firstBrowserOptions = Classic.chromeOptions();
            firstBrowserOptions.addArguments("--remote-debugging-port=" + port);
            running = new ChromeDriver(firstBrowserOptions);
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
            driver.get(Classic.page("classic/leafground/input.html", "https://www.leafground.com/input.xhtml"));

            // The same field tasks as TextFieldExample, each field found from its heading
            WebElement email = driver.findElement(fieldAfter("Type email and Tab"));
            email.sendKeys("learner@example.com" + Keys.TAB);
            WebElement appendText = driver.findElement(fieldAfter("Append Country to this City"));
            appendText.sendKeys(" India" + Keys.TAB);
            WebElement retrieveTextField = driver.findElement(fieldAfter("Retrieve the typed text"));
            System.out.println("Get the Text in Textbox : " + retrieveTextField.getDomProperty("value"));
            WebElement clearTextField = driver.findElement(fieldAfter("Clear the typed text"));
            clearTextField.clear();
            WebElement disabledTextField = driver.findElement(fieldAfter("Verify if text box is disabled"));
            System.out.println("Text Disable is : " + disabledTextField.isEnabled());

            if (running != null) {
                String seenByFirst = running.findElement(fieldAfter("Type email and Tab")).getDomProperty("value");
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
