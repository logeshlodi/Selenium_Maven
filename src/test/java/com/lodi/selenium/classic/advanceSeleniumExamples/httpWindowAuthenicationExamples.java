package com.lodi.selenium.classic.advanceSeleniumExamples;

import java.nio.file.Path;
import java.util.Optional;

import org.openqa.selenium.By;
import org.openqa.selenium.HasAuthentication;
import org.openqa.selenium.UsernameAndPassword;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import com.lodi.selenium.classic.Classic;

/**
 * Two ways through an HTTP Basic Authentication pop-up (the browser's own login window, which
 * Selenium cannot type into). Topic 1 (browser options), and topic 8 because the pop-up is not
 * a JavaScript alert. The user name and password are the public demo values of
 * the-internet.herokuapp.com.
 *
 * <ol>
 *   <li>The laptop way: load a third-party "basic auth" Chrome extension, enter the URL, user
 *       name and password on the extension's page, then open the site. The {@code .crx} is not in
 *       the repository: pass {@code -Dextension.basicauth=Extension/httpWindowAuthenication.crx}.</li>
 *   <li>The Selenium 4 way, used when no extension is given: {@code HasAuthentication.register}
 *       answers the pop-up for Chrome and Edge. No extension needed.</li>
 * </ol>
 * (The old trick {@code https://admin:admin@host/} in the URL also works in some browsers.)
 */
public class httpWindowAuthenicationExamples {

    private static final String SITE = "https://the-internet.herokuapp.com/basic_auth";

    public static void main(String[] args) {
        Optional<Path> crx = Classic.fileFromProperty("extension.basicauth", "the basic auth extension (.crx)");

        ChromeOptions options = new ChromeOptions();
        crx.ifPresent(file -> options.addExtensions(file.toFile()));
        ChromeDriver driver = new ChromeDriver(options);
        try {
            if (crx.isPresent()) {
                // Way 1: the extension's own page
                driver.get("chrome-extension://enhldmjbphoeibbpdhmjkchohnidgnah/popin.html");
                driver.findElement(By.id("url")).sendKeys(SITE);
                driver.findElement(By.id("username")).sendKeys("admin");
                driver.findElement(By.id("password")).sendKeys("admin");
                driver.findElement(By.xpath("//button[.='Add']")).click();
            } else {
                // Way 2: Selenium 4
                System.out.println("Using Selenium 4's HasAuthentication instead.");
                ((HasAuthentication) driver).register(UsernameAndPassword.of("admin", "admin"));
            }
            driver.get(SITE);
            System.out.println(driver.findElement(By.tagName("p")).getText());
        } finally {
            driver.quit();
        }
    }
}
