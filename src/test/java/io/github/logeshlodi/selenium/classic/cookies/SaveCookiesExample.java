package io.github.logeshlodi.selenium.classic.cookies;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Log in, then save every cookie of the session to a file, so {@link UseStoredCookiesExample} can
 * reuse the session without logging in. Topic 15 (cookies).
 *
 * <p>Changed: the file is {@code target/classic/cookies/Cookies.data} instead of
 * {@code Cookies.data} in the project folder. Session cookies work like a password, so they
 * must never be committed; {@code target/} is ignored by git. The expiry is saved as epoch
 * milliseconds (or {@code null}) so it can be read back exactly. The user name and password are
 * the placeholder values Guru99's demo page accepts. {@code lesson15_cookies/CookiesTest} keeps the
 * cookie in memory instead of a file. Checks that the login set cookies and that the file has them.
 *
 * <p>Runs on a local copy of the cookie login page by default ({@code site/classic/guru99}, which
 * sets a {@code demo_session} cookie); {@code -Dclassic.live=true} opens demo.guru99.com.
 *
 * <p>Cookie methods, for reference: {@code getCookies()}, {@code getCookieNamed(name)},
 * {@code addCookie(cookie)}, {@code deleteCookie(cookie)}, {@code deleteCookieNamed(name)},
 * {@code deleteAllCookies()}.
 */
public class SaveCookiesExample {

    /** Where the cookies are saved; {@link UseStoredCookiesExample} reads the same file. */
    static final Path COOKIE_FILE = Classic.outputDir("cookies").resolve("Cookies.data");

    /** The page with the login, local or live; {@link UseStoredCookiesExample} opens the same one. */
    static String page() {
        return Classic.page("classic/guru99/selenium_aut.html", "https://demo.guru99.com/test/cookie/selenium_aut.php");
    }

    public static void main(String[] args) throws IOException {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(page());
            driver.findElement(By.name("username")).sendKeys("abc123");
            driver.findElement(By.name("password")).sendKeys("123xyz");
            driver.findElement(By.name("submit")).click();

            Set<Cookie> cookies = driver.manage().getCookies();
            Classic.check(!cookies.isEmpty(), "the login set " + cookies.size() + " cookies");

            // One line per cookie: name;value;domain;path;expiry;secure
            try (BufferedWriter writer = Files.newBufferedWriter(COOKIE_FILE)) {
                for (Cookie cookie : cookies) {
                    String expiry = cookie.getExpiry() == null ? "null" : Long.toString(cookie.getExpiry().getTime());
                    String line = cookie.getName() + ";" + cookie.getValue() + ";" + cookie.getDomain() + ";" + cookie.getPath()
                            + ";" + expiry + ";" + cookie.isSecure();
                    writer.write(line);
                    writer.newLine();
                    System.out.println("Cookie : " + cookie.getName() + " (domain " + cookie.getDomain() + ")");
                }
            }
            System.out.println("Saved to " + COOKIE_FILE.toAbsolutePath());
            Classic.checkEquals(cookies.size(), Files.readAllLines(COOKIE_FILE).size(), "one line per cookie in the file");
        } finally {
            driver.quit();
        }
    }
}
