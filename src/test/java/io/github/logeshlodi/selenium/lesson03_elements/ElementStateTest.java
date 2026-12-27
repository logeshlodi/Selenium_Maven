package io.github.logeshlodi.selenium.lesson03_elements;

import static org.assertj.core.api.Assertions.assertThat;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 3: reading an element's state and asserting on it.
 *
 * <p>Attributes and properties are different things. The attribute is what the HTML says
 * ({@code value="Logesh"}); the property is the live value after the user typed. Selenium 4
 * has {@code getDomAttribute} and {@code getDomProperty} for them. The older
 * {@code getAttribute} guessed between the two and is deprecated.
 */
@BrowserTest
@DisplayName("Topic 3: element state and assertions")
class ElementStateTest {

    private WebDriver driver;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        driver.get(site.url("elements.html"));
    }

    @Test
    @DisplayName("displayed, enabled and selected")
    void state() {
        assertThat(driver.findElement(By.id("status")).isDisplayed()).isTrue();
        assertThat(driver.findElement(By.id("secret")).isDisplayed()).isFalse();
        // getText returns only visible text, so a hidden element gives "".
        assertThat(driver.findElement(By.id("secret")).getText()).isEmpty();
        assertThat(driver.findElement(By.id("locked")).isEnabled()).isFalse();
        assertThat(driver.findElement(By.id("terms")).isSelected()).isTrue();
        assertThat(driver.findElement(By.id("newsletter")).isSelected()).isFalse();
    }

    @Test
    @DisplayName("attribute versus property")
    void attributeVersusProperty() {
        WebElement name = driver.findElement(By.id("name"));
        name.clear();
        name.sendKeys("Asha");

        assertThat(name.getDomAttribute("value")).as("what the HTML says").isEqualTo("Logesh");
        assertThat(name.getDomProperty("value")).as("what the field holds now").isEqualTo("Asha");
        assertThat(name.getDomAttribute("maxlength")).isEqualTo("20");
        // The link's attribute is what was written; the property is the full URL.
        assertThat(driver.findElement(By.id("docs")).getDomProperty("href")).startsWith("https://www.selenium.dev/");
    }

    @Test
    @DisplayName("text, CSS value, tag and size")
    void textAndStyle() {
        WebElement status = driver.findElement(By.id("status"));
        assertThat(status.getText()).isEqualTo("Order ready");
        assertThat(status.getTagName()).isEqualTo("p");
        // Browsers report colours as rgb() or rgba(); compare the numbers, not the format.
        assertThat(status.getCssValue("color")).contains("20, 83, 45");
        assertThat(status.getRect().getWidth()).isPositive();
    }

    @Test
    @DisplayName("soft assertions report every failed check at once")
    void softAssertions() {
        // A normal assertion stops at the first failure. Soft assertions collect all of them,
        // which helps when one page has many independent checks.
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(driver.getTitle()).isEqualTo("Element state");
            softly.assertThat(driver.findElements(By.cssSelector("#items li"))).hasSize(3);
            softly.assertThat(driver.findElement(By.id("status")).getDomAttribute("title")).contains("ready");
        });
    }
}
