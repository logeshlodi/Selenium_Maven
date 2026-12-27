package io.github.logeshlodi.selenium.classic.advanced;

import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * The same certificate check in Firefox, with {@code setAcceptInsecureCerts(false)} as on the
 * laptop: Firefox then shows its "Warning: Potential Security Risk" page instead of the site
 * (geckodriver may also report the error as an exception). Then {@code true}, which reaches the
 * page. Topic 1.
 *
 * <p>With no argument both runs happen and are checked: {@code false} does not reach the page,
 * {@code true} does. {@code -Dexec.args=true} or {@code false} runs only that one. By default the
 * page is a local HTTPS page with a self-signed certificate ({@link Classic#selfSignedPage()});
 * {@code -Dclassic.live=true} opens self-signed.badssl.com.
 */
public class UntrustedCertificateFirefoxExample {

    public static void main(String[] args) {
        List<Boolean> runs = args.length > 0 ? List.of(Boolean.parseBoolean(args[0])) : List.of(false, true);
        String page = Classic.live() ? "https://self-signed.badssl.com/" : Classic.selfSignedPage();
        String pageTitle = Classic.live() ? "self-signed.badssl.com" : Classic.SELF_SIGNED_TITLE;
        for (boolean accept : runs) {
            FirefoxOptions firefoxOptions = Classic.firefoxOptions();
            firefoxOptions.setAcceptInsecureCerts(accept);
            WebDriver driver = new FirefoxDriver(firefoxOptions);
            String title;
            try {
                try {
                    driver.get(page);
                    title = driver.getTitle();
                } catch (WebDriverException e) {
                    title = "(" + e.getClass().getSimpleName() + ": the certificate was refused)";
                }
                System.out.println("acceptInsecureCerts=" + accept + ", the page title is : " + title);
            } finally {
                driver.quit();
            }
            if (accept) {
                Classic.checkEquals(pageTitle, title, "with acceptInsecureCerts=true Firefox shows the page");
            } else {
                Classic.check(!pageTitle.equals(title), "with acceptInsecureCerts=false Firefox does not show the page");
            }
        }
    }
}
