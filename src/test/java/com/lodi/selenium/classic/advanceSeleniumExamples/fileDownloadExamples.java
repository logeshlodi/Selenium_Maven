package com.lodi.selenium.classic.advanceSeleniumExamples;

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

import com.lodi.selenium.classic.Classic;

/**
 * Download files and check that a file arrived in the download folder. Topic 13 (files).
 *
 * <p>Changed: the laptop version looked in {@code C:\Users\<user>\Downloads} after a fixed
 * 3-second sleep. Now Chrome's {@code download.default_directory} preference sends downloads to
 * {@code target/classic/downloads}, and a {@code FluentWait} polls that folder until the file is
 * there; "File is Not Present" now stops the program. {@code t13_files/FileUploadDownloadTest}
 * does the same against the local practice site and also shows Selenium 4's managed downloads
 * ({@code HasDownloads}), which work on a Grid too.
 *
 * <p>Runs on a local copy of LeafGround's download page by default ({@code site/classic/leafground},
 * which serves a real {@code testleaf.xlsx} and {@code testleaf.txt}) and checks both files;
 * {@code -Dclassic.live=true} opens the laptop's address on LeafGround, which has redesigned its
 * site since.
 */
public class fileDownloadExamples {

    public static void main(String[] args) throws IOException {
        Path downloads = Classic.outputDir("downloads").toAbsolutePath();
        List<String> expectedFiles = Classic.live() ? List.of("testleaf.xlsx") : List.of("testleaf.xlsx", "testleaf.txt");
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
            String downloadPage = Classic.page("classic/leafground/download.html", "http://www.leafground.com/pages/download.html");
            driver.get(downloadPage);
            driver.findElement(By.partialLinkText("Download Excel")).click();
            driver.findElement(By.partialLinkText("Download PDF")).click();
            driver.navigate().back();
            driver.findElement(By.partialLinkText("Download Text")).click();
            driver.navigate().back();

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
