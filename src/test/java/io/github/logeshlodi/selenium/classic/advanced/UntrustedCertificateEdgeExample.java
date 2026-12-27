package io.github.logeshlodi.selenium.classic.advanced;

import java.time.Duration;

import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Open a site with a self-signed certificate in Edge: {@code setAcceptInsecureCerts(true)}.
 * Topic 1 (browser options). Selenium Manager finds msedgedriver, so no driver path is needed.
 *
 * <p>By default the page is a local HTTPS page with a self-signed certificate
 * ({@link Classic#selfSignedPage()}); the program checks that Edge shows the page itself.
 * {@code -Dclassic.live=true} opens self-signed.badssl.com.
 *
 * <p>Dec 2026: in one CI live run Edge never finished loading self-signed.badssl.com, and with
 * Selenium's default page-load timeout (5 minutes) the program hung. It now sets a 30-second
 * page-load timeout and, if the page does not load in time, tries once more in a new Edge window.
 */
public class UntrustedCertificateEdgeExample {

    public static void main(String[] args) {
        String page = Classic.live() ? "https://self-signed.badssl.com/" : Classic.selfSignedPage();
        for (int attempt = 1; ; attempt++) {
            EdgeOptions edgeOptions = Classic.edgeOptions();
            // Accept insecure certificates
            edgeOptions.setAcceptInsecureCerts(true);
            WebDriver driver = new EdgeDriver(edgeOptions);
            try {
                driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
                driver.get(page);
                System.out.println("The page title is : " + driver.getTitle());
                Classic.checkEquals(Classic.live() ? "self-signed.badssl.com" : Classic.SELF_SIGNED_TITLE, driver.getTitle(),
                        "Edge opened the page despite its certificate");
                return;
            } catch (TimeoutException e) {
                if (attempt == 2) {
                    throw e;
                }
                System.out.println("The page did not load in 30 seconds; trying once more in a new Edge window");
            } finally {
                driver.quit();
            }
        }
    }
}
