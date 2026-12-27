package io.github.logeshlodi.selenium.classic.advanced;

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
 */
public class UntrustedCertificateEdgeExample {

    public static void main(String[] args) {
        EdgeOptions edgeOptions = Classic.edgeOptions();
        // Accept insecure certificates
        edgeOptions.setAcceptInsecureCerts(true);
        WebDriver driver = new EdgeDriver(edgeOptions);
        try {
            driver.get(Classic.live() ? "https://self-signed.badssl.com/" : Classic.selfSignedPage());
            System.out.println("The page title is : " + driver.getTitle());
            Classic.checkEquals(Classic.live() ? "self-signed.badssl.com" : Classic.SELF_SIGNED_TITLE, driver.getTitle(),
                    "Edge opened the page despite its certificate");
        } finally {
            driver.quit();
        }
    }
}
