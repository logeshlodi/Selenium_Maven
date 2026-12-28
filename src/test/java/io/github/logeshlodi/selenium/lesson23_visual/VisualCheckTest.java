package io.github.logeshlodi.selenium.lesson23_visual;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import io.github.logeshlodi.selenium.support.Browser;
import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 23: visual checks. A functional test passes when the button is there and clickable; it
 * does not notice that the button turned red or the price slid under the logo. A visual check
 * compares a screenshot with an approved picture.
 *
 * <p>Rules that keep visual checks useful instead of flaky:
 * <ul>
 *   <li>Compare an element, not the whole page, so unrelated changes do not fail the check.</li>
 *   <li>Hide what changes on every run (clocks, adverts, random data) before the screenshot.</li>
 *   <li>Allow a small difference and a colour tolerance for anti-aliasing.</li>
 *   <li>Keep baselines per browser and system ({@link VisualBaseline#folderFor}).</li>
 * </ul>
 * The baselines here live in a temporary folder so every run starts clean; in a real project they
 * are committed, for example under {@code src/test/resources/baselines}.
 */
@BrowserTest
@DisplayName("Topic 23: visual checks")
class VisualCheckTest {

    private WebDriver driver;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        driver.get(site.url("visual.html"));
    }

    @Test
    @DisplayName("the same card twice gives the same picture once the clock is hidden")
    void stableAfterMasking() throws Exception {
        hide("#clock");
        BufferedImage first = card();
        Thread.sleep(1100); // let the clock tick; hidden, it changes nothing
        BufferedImage second = card();

        assertThat(ImageDiff.compare(first, second, 8).differentShare()).isZero();
    }

    @Test
    @DisplayName("without masking, the ticking clock makes the pictures differ")
    void dynamicContentDiffers() throws Exception {
        BufferedImage first = card();
        Thread.sleep(1100);
        BufferedImage second = card();

        assertThat(ImageDiff.compare(first, second, 8).differentShare()).isPositive();
    }

    @Test
    @DisplayName("first run saves a baseline, the next run matches it")
    void baselineWorkflow(@TempDir Path root) {
        VisualBaseline baselines = new VisualBaseline(VisualBaseline.folderFor(root, Browser.configured().name()), 0.001, 8);
        hide("#clock");

        assertThat(baselines.check("price-card", card()).outcome()).isEqualTo(VisualBaseline.Outcome.NEW_BASELINE);
        assertThat(baselines.check("price-card", card()).outcome()).isEqualTo(VisualBaseline.Outcome.MATCHES);
    }

    @Test
    @DisplayName("a CSS change fails the check and saves a diff picture")
    void cssChangeIsCaught(@TempDir Path root) {
        VisualBaseline baselines = new VisualBaseline(VisualBaseline.folderFor(root, Browser.configured().name()), 0.001, 8);
        hide("#clock");
        baselines.check("price-card", card());

        driver.findElement(By.id("theme")).click(); // the button turns red

        VisualBaseline.Check check = baselines.check("price-card", card());
        assertThat(check.outcome()).isEqualTo(VisualBaseline.Outcome.DIFFERS);
        assertThat(check.differentShare()).as("share of changed pixels").isBetween(0.01, 0.5);
        assertThat(Files.exists(check.diff())).isTrue();
    }

    private BufferedImage card() {
        WebElement card = driver.findElement(By.id("card"));
        return ImageDiff.read(card.getScreenshotAs(OutputType.BYTES));
    }

    private void hide(String css) {
        // visibility keeps the space the element takes, so the layout around it does not move.
        ((JavascriptExecutor) driver).executeScript("document.querySelector(arguments[0]).style.visibility = 'hidden';", css);
    }
}
