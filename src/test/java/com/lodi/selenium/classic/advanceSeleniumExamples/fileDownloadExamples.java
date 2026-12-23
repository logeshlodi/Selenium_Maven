package com.lodi.selenium.classic.advanceSeleniumExamples;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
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
 * there. {@code t13_files/FileUploadDownloadTest} does the same against the local practice site
 * and also shows Selenium 4's managed downloads ({@code HasDownloads}), which work on a Grid too.
 * LeafGround has redesigned its site since; the old page addresses are kept as on the laptop.
 */
public class fileDownloadExamples {

    public static void main(String[] args) {
        Path downloads = Classic.outputDir("downloads").toAbsolutePath();
        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", Map.of(
                "download.default_directory", downloads.toString(),
                "download.prompt_for_download", false));

        WebDriver driver = new ChromeDriver(options);
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("http://www.leafground.com/pages/download.html");

            driver.findElement(By.partialLinkText("Download Excel")).click();

            driver.findElement(By.partialLinkText("Download PDF")).click();
            driver.navigate().back();

            driver.findElement(By.partialLinkText("Download Text")).click();
            driver.navigate().back();

            Path expected = downloads.resolve("testleaf.xlsx");
            try {
                new FluentWait<>(expected)
                        .withTimeout(Duration.ofSeconds(15))
                        .pollingEvery(Duration.ofMillis(300))
                        .until(Files::exists);
                System.out.println("File is Present: " + expected);
            } catch (TimeoutException e) {
                System.out.println("File is Not Present: " + expected);
            }
        } finally {
            driver.quit();
        }
    }
}
