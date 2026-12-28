package io.github.logeshlodi.selenium.classic.advanced;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Local storage and session storage, the browser storage that many single-page apps use instead
 * of cookies (a login token, a cart, a "do not show again" flag). Read, write and clear it with
 * JavaScript. Topic 15 (cookies); compare {@code cookies.SaveCookiesExample}.
 *
 * <p>What it teaches: both survive a reload; local storage is shared by every tab of the site,
 * session storage belongs to one tab, so a new tab starts without it. Selenium 3's
 * {@code WebStorage} interface is gone from the browser drivers, so JavaScript is the way now.
 *
 * <p>Checks each value after the reload and in a new tab, and that {@code clear()} empties both.
 *
 * <p>Dec 2026 (control coverage): new program. Storage belongs to a site, so it needs one: it uses
 * {@code the-internet.herokuapp.com/login} ({@code -Dclassic.live=true}) or its local copy
 * {@code site/classic/theinternet/login.html} (the default). It stores made-up practice values only.
 */
public class WebStorageExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            String page = Classic.page("classic/theinternet/login.html", "https://the-internet.herokuapp.com/login");
            driver.get(page);
            JavascriptExecutor js = (JavascriptExecutor) driver;

            js.executeScript("localStorage.setItem('practice-theme', 'dark');"
                    + "sessionStorage.setItem('practice-step', '2');");
            Classic.checkEquals("dark", js.executeScript("return localStorage.getItem('practice-theme');"), "local storage holds the value");
            Classic.checkEquals("2", js.executeScript("return sessionStorage.getItem('practice-step');"), "session storage holds the value");

            driver.navigate().refresh();
            Classic.checkEquals("dark", js.executeScript("return localStorage.getItem('practice-theme');"), "local storage survives a reload");
            Classic.checkEquals("2", js.executeScript("return sessionStorage.getItem('practice-step');"), "session storage survives a reload");

            // A new tab of the same site: local storage is shared, session storage is not
            String firstTab = driver.getWindowHandle();
            driver.switchTo().newWindow(WindowType.TAB);
            driver.get(page);
            Classic.checkEquals("dark", js.executeScript("return localStorage.getItem('practice-theme');"), "a new tab sees the local storage");
            Classic.checkEquals(null, js.executeScript("return sessionStorage.getItem('practice-step');"), "a new tab starts without the session storage");
            driver.close();
            driver.switchTo().window(firstTab);

            // Every key, then empty both
            System.out.println("Keys in local storage: " + js.executeScript("return Object.keys(localStorage);"));
            js.executeScript("localStorage.clear(); sessionStorage.clear();");
            Classic.checkEquals(0L, js.executeScript("return localStorage.length + sessionStorage.length;"), "clear() emptied both");
        } finally {
            driver.quit();
        }
    }
}
