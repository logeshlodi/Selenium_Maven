package io.github.logeshlodi.selenium.classic.capabilities;

import java.nio.file.Path;
import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Opera in private mode. Topic 1 (browser options).
 *
 * <p>On the laptop this file was fully commented out, because Selenium 4 removed
 * {@code OperaDriver} and {@code OperaOptions}. Opera is built on Chromium, so the Selenium 4 way
 * is {@code ChromeOptions} with Opera's program as the binary, plus Opera's {@code --private}
 * switch, and Opera's own driver, operadriver (a chromedriver build that accepts Opera), from
 * github.com/operasoftware/operachromiumdriver/releases. Pick the operadriver release made for
 * your Opera version (its release notes say which). Selenium Manager does not download operadriver.
 *
 * <p>Pass the path to Opera's program, for example
 * {@code -Dopera.binary="C:\Users\<you>\AppData\Local\Programs\Opera\opera.exe"}, and to
 * operadriver, {@code -Dopera.driver=C:\tools\operadriver.exe}; without Opera the program prints
 * "Skipped: needs Opera's program file" and stops. With it, it opens a local page (or chercher.tech
 * with {@code -Dclassic.live=true}) and checks that it opened.
 *
 * <p>Dec 2026: {@code -Dopera.driver} added, and CI now runs this program: the job installs Opera
 * from Opera's apt repository and the matching operadriver ({@code .github/scripts/install-opera.sh}).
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
        // operadriver is an older chromedriver build: without this it answers in the old (pre-W3C)
        // protocol and refuses the session with "Missing or invalid capabilities".
        options.setExperimentalOption("w3c", true);

        // operadriver, when given; otherwise webdriver.chrome.driver or a chromedriver on the PATH.
        ChromeDriverService.Builder service = new ChromeDriverService.Builder();
        String operaDriver = System.getProperty("opera.driver", "").strip();
        if (!operaDriver.isEmpty()) {
            service.usingDriverExecutable(Path.of(operaDriver).toFile());
        }
        WebDriver driver = new ChromeDriver(service.build(), options);
        try {
            driver.get(Classic.page("classic/index.html", "https://chercher.tech"));
            System.out.println(driver.getTitle());
            Classic.check(!driver.getTitle().isBlank(), "the page opened in Opera: " + driver.getTitle());
        } finally {
            driver.quit();
        }
    }
}
