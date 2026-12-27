package io.github.logeshlodi.selenium.classic.capabilities;

import java.nio.file.Path;
import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Opera in private mode. Topic 1 (browser options).
 *
 * <p>On the laptop this file was fully commented out, because Selenium 4 removed
 * {@code OperaDriver} and {@code OperaOptions}. Opera is built on Chromium, so the Selenium 4 way
 * is {@code ChromeOptions} with Opera's program as the binary, plus Opera's {@code --private}
 * switch. Opera is not a supported browser: Selenium Manager does not download operadriver, and
 * the chromedriver it picks must match Opera's Chromium version, so this may need a matching
 * driver on the PATH.
 *
 * <p>Pass the path to Opera's program, for example
 * {@code -Dopera.binary="C:\Users\<you>\AppData\Local\Programs\Opera\opera.exe"}; without it the
 * program prints "Skipped: needs Opera's program file" and stops (CI has no Opera). With it, it
 * opens a local page (or chercher.tech with {@code -Dclassic.live=true}) and checks that it opened.
 */
public class OperaPrivateExample {

    public static void main(String[] args) {
        Optional<Path> opera = Classic.fileFromProperty("opera.binary", "Opera's program file (Opera installed)");
        if (opera.isEmpty()) {
            return;
        }
        ChromeOptions options = Classic.chromeOptions();
        options.setBinary(opera.get().toFile());
        options.addArguments("--private");
        WebDriver driver = new ChromeDriver(options);
        try {
            driver.get(Classic.page("classic/index.html", "https://chercher.tech"));
            System.out.println(driver.getTitle());
            Classic.check(!driver.getTitle().isBlank(), "the page opened in Opera: " + driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
