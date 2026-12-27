package io.github.logeshlodi.selenium.classic.capabilities;

import java.util.List;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Start Chrome in incognito mode with {@code ChromeOptions.addArguments("--incognito")}.
 * Topic 1 (browser options); the package name is from Selenium 3, when this was done with
 * {@code DesiredCapabilities}:
 * <pre>
 * DesiredCapabilities capabilities = DesiredCapabilities.chrome();   // gone in Selenium 4
 * capabilities.setCapability(ChromeOptions.CAPABILITY, options);
 * </pre>
 * In Selenium 4 the options class is the capabilities object, and it is passed straight to the
 * driver. Note that every new {@code ChromeDriver} already starts with a fresh, empty profile.
 *
 * <p>Checks that the switch is in the options the driver got and that the page opened (a web page
 * cannot tell whether it is in a private window, by design). Opens a local page by default;
 * {@code -Dclassic.live=true} opens chercher.tech.
 */
public class ChromeIncognitoExample {

    public static void main(String[] args) {
        ChromeOptions options = Classic.chromeOptions();
        options.addArguments("--incognito");
        WebDriver driver = new ChromeDriver(options);
        try {
            driver.get(Classic.page("classic/index.html", "https://chercher.tech"));
            System.out.println(driver.getTitle());
            Classic.check(arguments(options).contains("--incognito"), "Chrome was started with --incognito");
            Classic.check(!driver.getTitle().isBlank(), "the page opened: " + driver.getTitle());
        } finally {
            driver.quit();
        }
    }

    @SuppressWarnings("unchecked")
    static List<String> arguments(org.openqa.selenium.Capabilities options) {
        Object browserOptions = options.asMap().values().stream()
                .filter(value -> value instanceof Map<?, ?> map && map.containsKey("args"))
                .findFirst().orElse(Map.of());
        return (List<String>) ((Map<String, Object>) browserOptions).getOrDefault("args", List.of());
    }
}
