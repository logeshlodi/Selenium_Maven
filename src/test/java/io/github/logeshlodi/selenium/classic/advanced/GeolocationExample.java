package io.github.logeshlodi.selenium.classic.advanced;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Pretend to be somewhere else: give the browser a location, allow the site to read it, and check
 * what the page shows. Useful for store finders, delivery areas and anything that asks "where are
 * you?". Chrome and Edge do it through the Chrome DevTools Protocol with
 * {@code executeCdpCommand}: {@code Browser.grantPermissions} answers the permission question
 * before it is asked, and {@code Emulation.setGeolocationOverride} sets the place.
 *
 * <p>Checks the latitude and longitude the page prints (Chennai, 13.0827, 80.2707). Firefox does
 * the same with preferences ({@code geo.provider.network.url}); the tested version of this topic,
 * {@code lesson26_more_controls}, shows both.
 *
 * <p>Dec 2026 (control coverage): new program. It uses {@code the-internet.herokuapp.com/geolocation}
 * ({@code -Dclassic.live=true}) or its local copy {@code site/classic/theinternet/geolocation.html}
 * (the default). The location is made up; nothing real is read.
 */
public class GeolocationExample {

    private static final double LATITUDE = 13.0827;
    private static final double LONGITUDE = 80.2707;

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            String page = Classic.page("classic/theinternet/geolocation.html", "https://the-internet.herokuapp.com/geolocation");
            URI address = URI.create(page);
            String origin = address.getScheme() + "://" + address.getAuthority();

            driver.executeCdpCommand("Browser.grantPermissions", Map.of("origin", origin, "permissions", List.of("geolocation")));
            driver.executeCdpCommand("Emulation.setGeolocationOverride",
                    Map.of("latitude", LATITUDE, "longitude", LONGITUDE, "accuracy", 100));

            driver.get(page);
            driver.findElement(By.xpath("//button[normalize-space()='Where am I?']")).click();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            double latitude = Double.parseDouble(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("lat-value"))).getText());
            double longitude = Double.parseDouble(driver.findElement(By.id("long-value")).getText());
            System.out.println("The page says: " + latitude + ", " + longitude);
            Classic.check(Math.abs(latitude - LATITUDE) < 0.0001, "latitude " + latitude + " is the one we set");
            Classic.check(Math.abs(longitude - LONGITUDE) < 0.0001, "longitude " + longitude + " is the one we set");
        } finally {
            driver.quit();
        }
    }
}
