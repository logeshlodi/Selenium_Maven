package io.github.logeshlodi.selenium.lesson22_responsive;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;

import io.github.logeshlodi.selenium.support.Browser;
import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 22: responsive design. A page has to work at every width, so the test resizes the window
 * and checks the layout the designer asked for, at each breakpoint.
 *
 * <ul>
 *   <li>{@code driver.manage().window().setSize(...)} sets the outer window size. The page sees
 *       {@code window.innerWidth}, so the test reads that back and decides the expected layout
 *       from it: some browsers keep a minimum window width.</li>
 *   <li>Layout is checked with numbers, not pictures: element rectangles, the page's scroll width,
 *       the computed {@code display} style. Numbers do not change with fonts or the operating system.</li>
 *   <li>Chrome and Edge can also pretend to be a phone (mobile emulation): a small screen, touch
 *       and a phone's user agent. The last test shows it.</li>
 * </ul>
 */
@BrowserTest
@DisplayName("Topic 22: responsive layout")
class ResponsiveLayoutTest {

    /** Widths around the page's breakpoints at 640 and 1024 pixels. */
    enum Viewport {
        PHONE(560, 900, 1), TABLET(820, 900, 2), DESKTOP(1280, 900, 3);

        final int width;
        final int height;
        final int columns;

        Viewport(int width, int height, int columns) {
            this.width = width;
            this.height = height;
            this.columns = columns;
        }
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(Viewport.class)
    @DisplayName("no sideways scrolling and the right number of columns")
    void layoutAtEachWidth(Viewport viewport, WebDriver driver, PracticeSite site) {
        driver.manage().window().setSize(new Dimension(viewport.width, viewport.height));
        driver.get(site.url("responsive.html"));
        long innerWidth = number(driver, "return window.innerWidth;");

        // Nothing may stick out to the right: a page wider than the screen scrolls sideways.
        assertThat(number(driver, "return document.documentElement.scrollWidth;"))
                .as("page width at a %d px viewport", innerWidth).isLessThanOrEqualTo(innerWidth);

        assertThat(columns(driver)).isEqualTo(expectedColumns(innerWidth));
    }

    @Test
    @DisplayName("on a narrow screen the menu folds into a button that opens it")
    void menuFoldsAway(WebDriver driver, PracticeSite site) {
        driver.manage().window().setSize(new Dimension(Viewport.PHONE.width, Viewport.PHONE.height));
        driver.get(site.url("responsive.html"));
        assumeTrue(number(driver, "return window.innerWidth;") < 640, "this browser keeps its window wider than 640 px");

        WebElement button = driver.findElement(By.id("menu-button"));
        WebElement menu = driver.findElement(By.id("menu"));
        assertThat(button.isDisplayed()).isTrue();
        assertThat(menu.isDisplayed()).isFalse();

        button.click();

        assertThat(menu.isDisplayed()).isTrue();
        assertThat(button.getAttribute("aria-expanded")).isEqualTo("true");
    }

    @Test
    @DisplayName("on a wide screen the menu shows and the button hides")
    void menuShowsOnDesktop(WebDriver driver, PracticeSite site) {
        driver.manage().window().setSize(new Dimension(Viewport.DESKTOP.width, Viewport.DESKTOP.height));
        driver.get(site.url("responsive.html"));

        assertThat(driver.findElement(By.id("menu")).isDisplayed()).isTrue();
        assertThat(driver.findElement(By.id("menu-button")).isDisplayed()).isFalse();
    }

    @Test
    @DisplayName("buttons and links are at least 44 by 44 px, big enough for a finger")
    void tapTargets(WebDriver driver, PracticeSite site) {
        driver.manage().window().setSize(new Dimension(Viewport.PHONE.width, Viewport.PHONE.height));
        driver.get(site.url("responsive.html"));
        driver.findElement(By.id("menu-button")).click();

        for (WebElement target : driver.findElements(By.cssSelector("button, #menu a"))) {
            if (target.isDisplayed()) {
                Rectangle box = target.getRect();
                assertThat(box.getHeight()).as("height of '%s'", target.getText()).isGreaterThanOrEqualTo(44);
                assertThat(box.getWidth()).as("width of '%s'", target.getText()).isGreaterThanOrEqualTo(44);
            }
        }
    }

    @Test
    @DisplayName("images shrink with their card and keep their shape")
    void imagesScale(WebDriver driver, PracticeSite site) {
        driver.manage().window().setSize(new Dimension(Viewport.PHONE.width, Viewport.PHONE.height));
        driver.get(site.url("responsive.html"));

        WebElement card = driver.findElement(By.cssSelector(".card"));
        WebElement image = card.findElement(By.tagName("img"));
        assertThat(image.getRect().getWidth()).isLessThanOrEqualTo(card.getRect().getWidth());
        // The picture is 1200 x 300: 4 to 1. A squashed picture would have another ratio.
        double ratio = (double) image.getRect().getWidth() / image.getRect().getHeight();
        assertThat(ratio).isBetween(3.9, 4.1);
    }

    @Test
    @DisplayName("Chrome and Edge mobile emulation: a phone's screen, touch and user agent")
    void mobileEmulation(PracticeSite site) {
        Browser browser = Browser.configured();
        AbstractDriverOptions<?> options = browser.options(Browser.headless());
        assumeTrue(options instanceof ChromiumOptions<?>, "mobile emulation is a Chrome and Edge feature");
        ((ChromiumOptions<?>) options).setExperimentalOption("mobileEmulation", Map.of(
                "deviceMetrics", Map.of("width", 390, "height", 844, "pixelRatio", 3.0, "touch", true),
                "userAgent", "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Mobile Safari/537.36"));
        WebDriver phone = browser.start(options);
        try {
            phone.get(site.url("responsive.html"));

            assertThat(number(phone, "return window.innerWidth;")).isEqualTo(390);
            assertThat((Boolean) ((JavascriptExecutor) phone).executeScript("return 'ontouchstart' in window;")).isTrue();
            assertThat(phone.findElement(By.id("menu-button")).isDisplayed()).isTrue();
            assertThat(columns(phone)).isEqualTo(1);
        } finally {
            phone.quit();
        }
    }

    private static int expectedColumns(long innerWidth) {
        return innerWidth < 640 ? 1 : innerWidth < 1024 ? 2 : 3;
    }

    /** Counts the cards that share the first card's top edge: that is one row. */
    private static int columns(WebDriver driver) {
        List<WebElement> cards = driver.findElements(By.cssSelector(".card"));
        int top = cards.getFirst().getRect().getY();
        return (int) cards.stream().filter(card -> card.getRect().getY() == top).count();
    }

    private static long number(WebDriver driver, String script) {
        return ((Number) ((JavascriptExecutor) driver).executeScript(script)).longValue();
    }
}
