package io.github.logeshlodi.selenium.classic.advanced;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.FluentWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Download files and check that a file arrived in the download folder. Topic 13 (files).
 *
 * <p>Changed: the laptop version looked in {@code C:\Users\<user>\Downloads} after a fixed
 * 3-second sleep. Now Chrome's {@code download.default_directory} preference sends downloads to
 * {@code target/classic/downloads}, and a {@code FluentWait} polls that folder until the file is
 * there; "File is Not Present" now stops the program. {@code lesson13_files/FileUploadDownloadTest}
 * does the same against the local practice site and also shows Selenium 4's managed downloads
 * ({@code HasDownloads}), which work on a Grid too.
 *
 * <p>Dec 2026: LeafGround's old download page ("Download Excel", "Download PDF", "Download Text")
 * is gone. The program now downloads a text file and a picture from the page the Selenium project
 * keeps for this, {@code www.selenium.dev/selenium/web/downloads/download.html}
 * ({@code -Dclassic.live=true}), or from its local copy ({@code site/classic/seleniumdev}, with the
 * files in {@code site/classic/downloads}), and checks that both arrived.
 */
public class FileDownloadExample {

    public static void main(String[] args) throws IOException {
        Path downloads = Classic.outputDir("downloads").toAbsolutePath();
        List<String> expectedFiles = List.of("file_1.txt", "file_2.jpg");
        for (String name : expectedFiles) {
            Files.deleteIfExists(downloads.resolve(name)); // so an old run's file does not count
        }
        ChromeOptions options = Classic.chromeOptions();
        options.setExperimentalOption("prefs", Map.of(
                "download.default_directory", downloads.toString(),
                "download.prompt_for_download", false));
        WebDriver driver = new ChromeDriver(options);
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            String downloadPage = Classic.page("classic/seleniumdev/download.html",
                    "https://www.selenium.dev/selenium/web/downloads/download.html");
            driver.get(downloadPage);
            driver.findElement(By.linkText("File 1")).click();
            driver.findElement(By.linkText("File 2")).click();

            for (String name : expectedFiles) {
                Path expected = downloads.resolve(name);
                try {
                    new FluentWait<>(expected)
                            .withTimeout(Duration.ofSeconds(15))
                            .pollingEvery(Duration.ofMillis(300))
                            .until(file -> Files.exists(file) && file.toFile().length() > 0);
                    System.out.println("File is Present: " + expected);
                } catch (TimeoutException e) {
                    System.out.println("File is Not Present: " + expected);
                }
                Classic.check(Files.exists(expected) && Files.size(expected) > 0, "the download arrived: " + expected);
            }
        } finally {
            driver.quit();
        }
    }
}
