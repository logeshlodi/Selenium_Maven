package io.github.logeshlodi.selenium.classic.advanced;

import java.nio.file.Path;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.HasAuthentication;
import org.openqa.selenium.UsernameAndPassword;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Two ways through an HTTP Basic Authentication pop-up (the browser's own login window, which
 * Selenium cannot type into). Topic 1 (browser options), and topic 8 because the pop-up is not
 * a JavaScript alert. The user name and password are the public demo values of
 * the-internet.herokuapp.com, which the local page accepts too.
 *
 * <ol>
 *   <li>The laptop way: load a third-party "basic auth" Chrome extension, enter the URL, user
 *       name and password on the extension's page, then open the site. The {@code .crx} is not in
 *       the repository: pass {@code -Dextension.basicauth=extensions/http-window-authentication.crx}.</li>
 *   <li>The Selenium 4 way, used when no extension is given (and in CI):
 *       {@code HasAuthentication.register} answers the pop-up for Chrome and Edge. No extension needed.</li>
 * </ol>
 * (The old trick {@code https://admin:admin@host/} in the URL also works in some browsers.)
 *
 * <p>Checks that the protected page says "Congratulations". By default the page is the local
 * practice site's {@code /basic_auth}, which asks for the login like the-internet does;
 * {@code -Dclassic.live=true} opens the-internet.herokuapp.com.
 */
public class HttpBasicAuthenticationExample {

    public static void main(String[] args) {
        String site = Classic.page("basic_auth", "https://the-internet.herokuapp.com/basic_auth");
        String extension = System.getProperty("extension.basicauth");
        Optional<Path> crx = extension == null || extension.isBlank()
                ? Optional.empty()
                : Classic.fileFromProperty("extension.basicauth", "the basic auth extension (.crx)");
        if (extension != null && !extension.isBlank() && crx.isEmpty()) {
            return; // a path was given but the file is not there; fileFromProperty said so
        }
        ChromeOptions options = Classic.chromeOptions();
        crx.ifPresent(file -> options.addExtensions(file.toFile()));
        ChromeDriver driver = new ChromeDriver(options);
        try {
            if (crx.isPresent()) {
                // Way 1: the extension's own page
                driver.get("chrome-extension://enhldmjbphoeibbpdhmjkchohnidgnah/popin.html");
                driver.findElement(By.id("url")).sendKeys(site);
                driver.findElement(By.id("username")).sendKeys("admin");
                driver.findElement(By.id("password")).sendKeys("admin");
                driver.findElement(By.xpath("//button[.='Add']")).click();
            } else {
                // Way 2: Selenium 4
                System.out.println("Using Selenium 4's HasAuthentication instead.");
                ((HasAuthentication) driver).register(UsernameAndPassword.of("admin", "admin"));
            }
            driver.get(site);
            String text = driver.findElement(By.tagName("p")).getText();
            System.out.println(text);
            Classic.check(text.contains("Congratulations"), "the protected page opened with the login");
        } finally {
            driver.quit();
        }
    }
}
