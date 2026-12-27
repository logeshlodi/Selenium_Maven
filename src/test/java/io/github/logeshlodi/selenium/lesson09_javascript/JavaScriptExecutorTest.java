package io.github.logeshlodi.selenium.lesson09_javascript;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 9: running JavaScript in the page with {@link JavascriptExecutor}.
 *
 * <p>Use it to read what WebDriver cannot (a page variable, whether an element is in view) or
 * to prepare state. Don't use it to click or type in a test of user behaviour: a JavaScript
 * click works even on a covered or hidden button, so the test can pass while a real user
 * could not do the same. Selenium returns JavaScript numbers as {@code Long} or {@code Double}.
 */
@BrowserTest
@DisplayName("Topic 9: JavaScript executor and scrolling")
class JavaScriptExecutorTest {

    private WebDriver driver;
    private JavascriptExecutor js;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        this.js = (JavascriptExecutor) driver;
        driver.get(site.url("long-page.html"));
    }

    @Test
    @DisplayName("return values from a script")
    void returnValues() {
        assertThat(js.executeScript("return document.title;")).isEqualTo("Long page");
        assertThat(js.executeScript("return 6 * 7;")).isEqualTo(42L);
        assertThat(js.executeScript("return document.readyState;")).isEqualTo("complete");
    }

    @Test
    @DisplayName("pass arguments, including elements, to a script")
    void arguments() {
        Object total = js.executeScript("return window.cartTotal(arguments[0]);", List.of(10, 20, 30));
        assertThat(total).isEqualTo(60L);

        WebElement button = driver.findElement(By.id("hidden-by-scroll"));
        assertThat(js.executeScript("return arguments[0].textContent;", button)).isEqualTo("Subscribe");
    }

    @Test
    @DisplayName("scroll an element into view with JavaScript")
    void scrollWithJavaScript() {
        WebElement button = driver.findElement(By.id("hidden-by-scroll"));
        assertThat(isInViewport(button)).isFalse();

        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", button);

        assertThat(isInViewport(button)).isTrue();
        button.click();
        assertThat(driver.findElement(By.id("footer-result")).getText()).isEqualTo("Subscribed");
    }

    @Test
    @DisplayName("scroll with the Actions wheel (Selenium 4), no JavaScript needed")
    void scrollWithActions() {
        WebElement button = driver.findElement(By.id("hidden-by-scroll"));

        // The wheel scrolls by pixels, like a user's mouse wheel. Actions also has
        // scrollToElement(element); at the time of writing Firefox rejects it for an element far
        // below the window (MoveTargetOutOfBoundsException), so this example scrolls by amount.
        new Actions(driver).scrollByAmount(0, button.getRect().getY()).perform();

        // A wheel scroll can finish a moment after perform() returns, so wait for the result.
        Boolean inView = new WebDriverWait(driver, Duration.ofSeconds(3)).until(webDriver -> isInViewport(button));
        assertThat(inView).isTrue();
    }

    @Test
    @DisplayName("an asynchronous script calls back when it is done")
    void asyncScript() {
        Object result = js.executeAsyncScript(
                "const done = arguments[arguments.length - 1];"
                        + "setTimeout(() => done('finished after 300 ms'), 300);");

        assertThat(result).isEqualTo("finished after 300 ms");
    }

    /** True when at least part of the element is inside the visible window. */
    private boolean isInViewport(WebElement element) {
        return (Boolean) js.executeScript(
                "const r = arguments[0].getBoundingClientRect();"
                        + "return r.bottom > 0 && r.top < window.innerHeight;", element);
    }
}
