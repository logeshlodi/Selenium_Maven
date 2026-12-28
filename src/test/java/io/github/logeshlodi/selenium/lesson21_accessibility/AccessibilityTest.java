package io.github.logeshlodi.selenium.lesson21_accessibility;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 21: accessibility. About one in six people lives with a disability, and many countries
 * require public websites to meet WCAG 2.1 AA, so this is a quality gate, not a nice-to-have.
 *
 * <p>Two kinds of check, because a scanner finds only about a third of the problems:
 * <ol>
 *   <li>an automated axe-core scan, for missing labels, alt texts, names, contrast and language;</li>
 *   <li>checks a scanner cannot make: can you reach everything with Tab, in a sensible order, can you
 *       see where the focus is, and does a form error take you to the field and tell you why.</li>
 * </ol>
 */
@BrowserTest
@DisplayName("Topic 21: accessibility")
class AccessibilityTest {

    @Test
    @DisplayName("axe finds the typical mistakes on the broken form")
    void scanFindsProblems(WebDriver driver, PracticeSite site) {
        driver.get(site.url("a11y-broken.html"));

        List<Axe.Violation> violations = Axe.scan(driver);

        assertThat(violations).extracting(Axe.Violation::rule)
                .contains("html-has-lang", "image-alt", "label", "button-name", "color-contrast");
    }

    @Test
    @DisplayName("the fixed form has no WCAG A or AA violations")
    void fixedFormPasses(WebDriver driver, PracticeSite site) {
        driver.get(site.url("a11y-fixed.html"));

        // Printing the list in the failure message tells the developer exactly what to fix.
        assertThat(Axe.scan(driver)).as("axe violations").isEmpty();
    }

    @Test
    @DisplayName("Tab reaches the skip link, the fields and the buttons in reading order")
    void keyboardOrder(WebDriver driver, PracticeSite site) {
        driver.get(site.url("a11y-fixed.html"));

        List<String> order = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            new Actions(driver).sendKeys(Keys.TAB).perform();
            order.add(focusedName(driver));
        }

        assertThat(order).containsExactly("Skip to the form", "Home", "name", "email", "Show help", "Sign up");
    }

    @Test
    @DisplayName("the element with the focus shows a visible outline")
    void focusIsVisible(WebDriver driver, PracticeSite site) {
        driver.get(site.url("a11y-fixed.html"));
        driver.findElement(By.id("name")).click();
        new Actions(driver).sendKeys(Keys.TAB).perform();

        WebElement email = driver.switchTo().activeElement();
        assertThat(email.getAttribute("id")).isEqualTo("email");
        // getCssValue reads the computed style, the same value the browser draws.
        assertThat(email.getCssValue("outline-style")).isEqualTo("solid");
        assertThat(email.getCssValue("outline-width")).isEqualTo("3px");
    }

    @Test
    @DisplayName("an empty submit moves the focus to the first invalid field and explains why")
    void errorsAreAnnounced(WebDriver driver, PracticeSite site) {
        driver.get(site.url("a11y-fixed.html"));

        driver.findElement(By.id("submit")).click();

        WebElement name = driver.findElement(By.id("name"));
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.attributeToBe(name, "aria-invalid", "true"));
        assertThat(driver.switchTo().activeElement()).isEqualTo(name);
        // aria-describedby is how a screen reader finds the message that belongs to the field.
        String errorId = name.getAttribute("aria-describedby");
        assertThat(driver.findElement(By.id(errorId)).getText()).isEqualTo("Enter your name.");
    }

    @Test
    @DisplayName("a correct form says so in a status region")
    void successIsAnnounced(WebDriver driver, PracticeSite site) {
        driver.get(site.url("a11y-fixed.html"));
        driver.findElement(By.id("name")).sendKeys("Logesh");
        driver.findElement(By.id("email")).sendKeys("learner@example.test");

        driver.findElement(By.id("email")).sendKeys(Keys.ENTER);

        WebElement result = driver.findElement(By.id("result"));
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.textToBePresentInElement(result, "Account created"));
        // role="status" makes a screen reader read the text out without moving the focus.
        assertThat(result.getAttribute("role")).isEqualTo("status");
    }

    /** The id of the focused field, or the visible text or aria-label of a link or button. */
    private static String focusedName(WebDriver driver) {
        return (String) ((JavascriptExecutor) driver).executeScript("""
                const e = document.activeElement;
                if (e.tagName === 'INPUT') return e.id;
                return e.getAttribute('aria-label') || e.textContent.trim();
                """);
    }
}
