package io.github.logeshlodi.selenium.lesson01_first_script;

import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.selenium.support.Browser;

/**
 * Topic 1: the first Selenium script, a plain {@code main} method.
 *
 * <p>This was {@code seleniumBasics.java}. The steps are the same: open a page, read its title,
 * URL and source, compare the title with the expected one, print some system properties, quit.
 * What changed and why:
 * <ul>
 *   <li>No {@code System.setProperty("webdriver.chrome.driver", "E:\\...")}: Selenium Manager
 *       finds the driver, so the script runs on any machine with Chrome, Firefox or Edge.</li>
 *   <li>{@code WebDriver} instead of {@code RemoteWebDriver} as the variable type: code against
 *       the interface, so the same lines work with every browser.</li>
 *   <li>Guru99's Mercury Tours demo is replaced by Selenium's own test page, which the Selenium
 *       project keeps online for exactly this purpose. Pass another URL and title as arguments.</li>
 *   <li>{@code quit()} sits in {@code finally}, so the browser closes even when a step fails.
 *       {@code System.exit(0)} is gone: it is not needed, and it hides failures from the caller.</li>
 *   <li>The whole page source is no longer printed; its length and first characters show the idea.</li>
 * </ul>
 * The laptop copy of {@code seleniumBasics} (December 2026) added a separator line before the title
 * check; it is kept here. Its other change, commenting out the driver path, is what Selenium Manager
 * already does for you.
 *
 * <p>Run it (the browser opens, so you can watch):
 * <pre>
 * ./mvnw -q test-compile exec:java -Dheadless=false
 * ./mvnw -q test-compile exec:java -Dexec.args="https://www.selenium.dev/selenium/web/web-form.html 'Web form'"
 * </pre>
 * {@link FirstScriptTest} runs the same steps as a JUnit test against the local practice site.
 */
public class FirstScriptExample {

    static final String DEFAULT_URL = "https://www.selenium.dev/selenium/web/web-form.html";
    static final String DEFAULT_TITLE = "Web form";

    public static void main(String[] args) {
        String baseUrl = args.length > 0 ? args[0] : DEFAULT_URL;
        String expectedTitle = args.length > 1 ? args[1] : DEFAULT_TITLE;

        // A first script is easier to follow with the browser visible: headless only when asked.
        Browser browser = Browser.configured();
        WebDriver driver = browser.start(browser.options(Browser.headless(false)));
        try {
            boolean passed = run(driver, baseUrl, expectedTitle);
            System.out.println(passed ? "Test Passed!" : "Test Failed");
            printSystemProperties();
        } finally {
            // Close every window and end the driver process.
            driver.quit();
        }
    }

    /** Opens the page, prints what Selenium can read from it, and checks the title. */
    static boolean run(WebDriver driver, String baseUrl, String expectedTitle) {
        driver.get(baseUrl);

        String title = driver.getTitle();
        System.out.println("The title of the page is: " + title);

        String currentUrl = driver.getCurrentUrl();
        System.out.println("The URL of the page is: " + currentUrl);

        String pageSource = driver.getPageSource();
        System.out.println("The page source has " + pageSource.length() + " characters and starts with: "
                + pageSource.substring(0, Math.min(80, pageSource.length())).replaceAll("\\s+", " "));

        // A separator line between what was read and the check (from the laptop version of seleniumBasics).
        System.out.println("-".repeat(90));

        // equals, not contentEquals: both are Strings, and equals is what readers expect.
        return expectedTitle.equals(title);
    }

    /** System properties a test framework often reads: where it runs, on which OS and Java. */
    static void printSystemProperties() {
        System.out.println("user.dir: " + System.getProperty("user.dir"));
        // "home" is not a standard property, so this prints null; user.home is the real one.
        System.out.println("home: " + System.getProperty("home"));
        System.out.println("user.home: " + System.getProperty("user.home"));
        System.out.println("os.name: " + System.getProperty("os.name"));
        System.out.println("java.runtime.version: " + System.getProperty("java.runtime.version"));
    }
}
