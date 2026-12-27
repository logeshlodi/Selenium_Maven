package io.github.logeshlodi.selenium.lesson10_shadow_dom;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 10: Shadow DOM. Web components (Salesforce Lightning, many design systems) keep their
 * HTML in a shadow root. {@code getShadowRoot()} (Selenium 4) returns a {@link SearchContext}
 * to search inside it.
 *
 * <p>Inside a shadow root only CSS selectors work, not XPath. Each nested component has its own
 * shadow root, so you step in one level at a time. A closed shadow root cannot be reached.
 */
@BrowserTest
@DisplayName("Topic 10: Shadow DOM")
class ShadowDomTest {

    private WebDriver driver;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        driver.get(site.url("shadow-dom.html"));
    }

    @Test
    @DisplayName("normal locators cannot see inside a shadow root")
    void hiddenFromNormalLocators() {
        assertThat(driver.findElements(By.cssSelector(".nickname"))).isEmpty();
    }

    @Test
    @DisplayName("search and type inside a shadow root")
    void insideShadowRoot() {
        SearchContext card = driver.findElement(By.id("card")).getShadowRoot();

        assertThat(card.findElement(By.cssSelector(".name")).getText()).isEqualTo("Logesh");
        card.findElement(By.cssSelector(".nickname")).sendKeys("Lodi");
        card.findElement(By.cssSelector(".save")).click();

        assertThat(card.findElement(By.cssSelector(".saved")).getText()).isEqualTo("Saved Lodi");
    }

    @Test
    @DisplayName("a shadow root inside a shadow root")
    void nestedShadowRoots() {
        SearchContext card = driver.findElement(By.id("card")).getShadowRoot();
        SearchContext badge = card.findElement(By.cssSelector("status-badge")).getShadowRoot();

        assertThat(badge.findElement(By.cssSelector(".badge")).getText()).isEqualTo("Active");
    }
}
