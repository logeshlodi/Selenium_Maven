package io.github.logeshlodi.selenium.lesson13_files;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;
import org.openqa.selenium.support.ui.FluentWait;

import io.github.logeshlodi.selenium.support.Browser;
import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 13: file upload and download.
 *
 * <p><b>Upload:</b> don't click the "Choose file" button; the dialog it opens belongs to the
 * operating system, which Selenium cannot control. Send the file's absolute path to the
 * {@code <input type="file">} instead. On a Selenium Grid, {@code RemoteWebDriver} uploads the
 * file to the node first when you set {@code setFileDetector(new LocalFileDetector())}.
 *
 * <p><b>Download:</b> two approaches. Many teams check the link with a plain HTTP request:
 * fast, works on every browser and Grid, and checks the file's content. When the browser's own
 * download must be tested, tell the browser where to save files, then wait for the file.
 */
@BrowserTest
@DisplayName("Topic 13: file upload and download")
class FileUploadDownloadTest {

    @Test
    @DisplayName("upload by sending the file path to the file input")
    void upload(WebDriver driver, PracticeSite site, @TempDir Path folder) throws IOException {
        Path file = Files.writeString(folder.resolve("resume.txt"), "Ten years of QA automation");
        driver.get(site.url("files.html"));

        driver.findElement(By.id("upload")).sendKeys(file.toAbsolutePath().toString());

        assertThat(driver.findElement(By.id("upload-result")).getText()).isEqualTo("Uploaded resume.txt (26 bytes)");
    }

    @Test
    @DisplayName("check a download link with an HTTP request")
    void downloadLinkWithHttp(WebDriver driver, PracticeSite site) throws Exception {
        driver.get(site.url("files.html"));
        String href = driver.findElement(By.id("report-link")).getDomProperty("href");

        try (HttpClient http = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build()) {
            HttpResponse<String> response = http.send(HttpRequest.newBuilder(URI.create(href)).build(),
                    HttpResponse.BodyHandlers.ofString());

            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.headers().firstValue("Content-Disposition")).hasValue("attachment; filename=\"report.csv\"");
            assertThat(response.body().lines()).hasSize(4).first().isEqualTo("id,test,status");
        }
    }

    @Test
    @DisplayName("let the browser download the file into a chosen folder")
    void browserDownload(PracticeSite site, @TempDir Path downloads) throws IOException {
        Browser browser = Browser.configured();
        AbstractDriverOptions<?> options = browser.options(Browser.headless());
        saveDownloadsIn(options, downloads);

        WebDriver driver = browser.start(options);
        try {
            driver.get(site.url("files.html"));
            driver.findElement(By.id("notes-link")).click();

            Path notes = downloads.resolve("notes.txt");
            new FluentWait<>(notes).withTimeout(Duration.ofSeconds(15)).pollingEvery(Duration.ofMillis(250))
                    .until(path -> Files.exists(path) && sizeOf(path) > 0);
            assertThat(Files.readString(notes)).startsWith("Release notes");
        } finally {
            driver.quit();
        }
    }

    /** Each browser family takes the download folder in its own way. */
    private static void saveDownloadsIn(AbstractDriverOptions<?> options, Path folder) {
        if (options instanceof ChromiumOptions<?> chromium) { // Chrome and Edge
            chromium.setExperimentalOption("prefs", Map.of(
                    "download.default_directory", folder.toAbsolutePath().toString(),
                    "download.prompt_for_download", false));
        } else if (options instanceof FirefoxOptions firefox) {
            firefox.addPreference("browser.download.folderList", 2);
            firefox.addPreference("browser.download.dir", folder.toAbsolutePath().toString());
            firefox.addPreference("browser.download.useDownloadDir", true);
            firefox.addPreference("browser.helperApps.neverAsk.saveToDisk", "text/plain");
        }
    }

    private static long sizeOf(Path path) {
        try {
            return Files.size(path);
        } catch (IOException e) {
            return 0;
        }
    }
}
