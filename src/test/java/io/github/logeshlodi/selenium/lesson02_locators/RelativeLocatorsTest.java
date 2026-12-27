package io.github.logeshlodi.selenium.lesson02_locators;

import static org.assertj.core.api.Assertions.assertThat;
import static org.openqa.selenium.support.locators.RelativeLocator.with;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 2b: relative locators (Selenium 4). Find an element by where it is on screen compared
 * with another one: above, below, toLeftOf, toRightOf, near.
 *
 * <p>Useful when an element has no good attribute but sits next to one that does, such as an
 * input under a label. They depend on layout, so a responsive page at another window size can
 * give another answer. {@code findElement} returns the closest match.
 */
@BrowserTest
@DisplayName("Topic 2: relative locators")
class RelativeLocatorsTest {

    private WebDriver driver;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        driver.get(site.url("locators.html"));
    }

    @Test
    @DisplayName("above, below, left of and right of")
    void directions() {
        By centre = By.id("centre");
        assertThat(driver.findElement(with(By.tagName("div")).above(centre)).getText()).isEqualTo("North");
        assertThat(driver.findElement(with(By.tagName("div")).below(centre)).getText()).isEqualTo("South");
        assertThat(driver.findElement(with(By.tagName("div")).toLeftOf(centre)).getText()).isEqualTo("West");
        assertThat(driver.findElement(with(By.tagName("div")).toRightOf(centre)).getText()).isEqualTo("East");
    }

    @Test
    @DisplayName("several conditions together")
    void chained() {
        By cell = with(By.tagName("div")).below(By.id("north")).toRightOf(By.id("west"));
        assertThat(driver.findElement(cell).getText()).isEqualTo("Centre");
    }

    @Test
    @DisplayName("the input below the first-name input")
    void inputBelowAnother() {
        assertThat(driver.findElement(with(By.tagName("input")).below(By.id("first-name"))).getDomAttribute("id"))
                .isEqualTo("email");
    }
}
