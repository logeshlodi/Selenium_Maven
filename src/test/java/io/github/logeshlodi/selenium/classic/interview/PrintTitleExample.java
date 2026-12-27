package io.github.logeshlodi.selenium.classic.interview;

import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Interview question: get the page title without {@code getTitle()}, through JavaScript.
 * Topic 9 (JavaScript executor).
 *
 * <p>Added: {@code quit()} in {@code finally}, so the browser does not stay open, and a check that
 * both ways give the same title. Runs on a local copy of LetCode's home page by default;
 * {@code -Dclassic.live=true} opens letcode.in.
 */
public class PrintTitleExample {

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/letcode/index.html", "https://letcode.in/"));
            Object title = driver.executeScript("return document.title");
            System.out.println(title);
            System.out.println("Same as getTitle(): " + driver.getTitle().equals(title));
            Classic.checkEquals(driver.getTitle(), title, "document.title through JavaScript equals getTitle()");
        } finally {
            driver.quit();
        }
    }
}
