package com.lodi.selenium.classic.cookiesExamples;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Date;
import java.util.List;

import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Reuse a saved session: read the cookies that {@link ReadCookieDetails} wrote, add them to a
 * new browser, and open the page that needs the login. Topic 15 (cookies).
 *
 * <p>Fixed while modernizing: a browser only accepts cookies for the site it is on, so the page
 * is opened first, then the cookies are added, then the page is loaded again (on the laptop the
 * cookies were added before any page was open, which Selenium rejects). The expiry is read back
 * from the file instead of being set to "now", {@code new Boolean(...)} (deprecated for removal)
 * became {@code Boolean.parseBoolean}, and {@code StringTokenizer} became {@code split}.
 * Run {@link ReadCookieDetails} first; without the file the program says so and stops.
 */
public class useStoredCookie {

    private static final String PAGE = "https://demo.guru99.com/test/cookie/selenium_aut.php";

    public static void main(String[] args) throws IOException {
        if (!Files.exists(ReadCookieDetails.COOKIE_FILE)) {
            System.out.println("No saved cookies at " + ReadCookieDetails.COOKIE_FILE.toAbsolutePath()
                    + ". Run ReadCookieDetails first.");
            return;
        }
        List<String> lines = Files.readAllLines(ReadCookieDetails.COOKIE_FILE);

        WebDriver driver = new ChromeDriver();
        try {
            driver.get(PAGE);
            for (String line : lines) {
                String[] token = line.split(";", -1);
                Date expiry = token[4].equals("null") ? null : new Date(Long.parseLong(token[4]));
                Cookie ck = new Cookie.Builder(token[0], token[1])
                        .domain(token[2])
                        .path(token[3])
                        .expiresOn(expiry)
                        .isSecure(Boolean.parseBoolean(token[5]))
                        .build();
                System.out.println(ck);
                driver.manage().addCookie(ck); // adds the stored cookie to this session
            }
            driver.get(PAGE);
            System.out.println("Title with the stored session: " + driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
