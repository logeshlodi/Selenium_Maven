package io.github.logeshlodi.selenium.classic.exceptions;

import java.net.MalformedURLException;
import java.net.URI;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.ie.InternetExplorerDriver;
import org.openqa.selenium.remote.RemoteWebDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Exception: the browser or driver cannot be reached. Topic 20 (Grid): the same happens when a
 * Grid address is wrong or the Grid is down.
 *
 * <p>The laptop version started Internet Explorer, which fails on a machine without IE or its
 * driver; IE was retired in 2022. Now the program asks for a browser at an address where nothing
 * listens (a free port on this machine), and prints what Selenium throws (a
 * {@code SessionNotCreatedException} caused by the refused connection;
 * {@code UnreachableBrowserException} in older versions). It checks that a
 * {@code WebDriverException} is thrown. Pass {@code -Dexec.args=ie} to try the laptop's
 * {@code InternetExplorerDriver} instead (Windows only).
 */
public class UnreachableBrowserExample {

    public static void main(String[] args) throws MalformedURLException {
        WebDriver driver = null;
        boolean thrown = false;
        try {
            if (args.length > 0 && args[0].equalsIgnoreCase("ie")) {
                driver = new InternetExplorerDriver();
            } else {
                String nobodyListens = "http://127.0.0.1:" + Classic.freePort() + "/";
                driver = new RemoteWebDriver(URI.create(nobodyListens).toURL(), Classic.chromeOptions());
            }
            driver.get(Classic.page("classic/google/index.html", "https://www.google.co.in"));
        } catch (WebDriverException e) {
            System.out.println("Thrown: " + e.getClass().getSimpleName()
                    + (e.getCause() != null ? ", caused by " + e.getCause().getClass().getSimpleName() : ""));
            thrown = true;
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
        Classic.check(thrown, "asking an address where no browser listens throws a WebDriverException");
    }
}
