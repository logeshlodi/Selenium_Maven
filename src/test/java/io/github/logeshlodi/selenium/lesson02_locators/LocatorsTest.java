package io.github.logeshlodi.selenium.lesson02_locators;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 2: the eight classic locator strategies.
 *
 * <p>Prefer, in this order: {@code id}, a test attribute such as {@code data-testid}, {@code name},
 * a short CSS selector. Use XPath when you need text or to walk up the tree. Avoid absolute
 * XPath ({@code /html/body/div[2]/...}): it breaks when anything above the element changes.
 */
@BrowserTest
@DisplayName("Topic 2: locators")
class LocatorsTest {

    private WebDriver driver;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        driver.get(site.url("locators.html"));
    }

    @Test
    @DisplayName("id, name, class name and tag name")
    void simpleLocators() {
        assertThat(driver.findElement(By.id("first-name")).getDomAttribute("placeholder")).isEqualTo("Your first name");
        assertThat(driver.findElement(By.name("email")).getDomAttribute("type")).isEqualTo("email");
        // className takes one class; "btn primary" would fail. Use CSS for several classes.
        assertThat(driver.findElements(By.className("btn"))).hasSize(2);
        assertThat(driver.findElement(By.tagName("h1")).getText()).isEqualTo("Locators");
    }

    @Test
    @DisplayName("link text and partial link text")
    void linkLocators() {
        assertThat(driver.findElement(By.linkText("Welcome page")).getDomAttribute("href")).isEqualTo("welcome.html");
        assertThat(driver.findElement(By.partialLinkText("practice pages")).getText()).isEqualTo("Back to all practice pages");
    }

    @Test
    @DisplayName("CSS selectors")
    void cssSelectors() {
        assertThat(driver.findElement(By.cssSelector("#first-name")).getDomAttribute("name")).isEqualTo("firstName");
        assertThat(driver.findElement(By.cssSelector("[data-testid='email-input']")).getDomAttribute("id")).isEqualTo("email");
        assertThat(driver.findElement(By.cssSelector("button.btn.primary")).getText()).isEqualTo("Sign up");
        assertThat(driver.findElement(By.cssSelector("#fruits li:nth-child(3)")).getText()).isEqualTo("Orange");
        assertThat(driver.findElement(By.cssSelector("input[id^='first']")).getDomAttribute("id")).isEqualTo("first-name");
    }

    @Test
    @DisplayName("XPath with text, contains and axes")
    void xpathLocators() {
        assertThat(driver.findElement(By.xpath("//button[text()='Cancel']")).getDomAttribute("class")).isEqualTo("btn");
        assertThat(driver.findElement(By.xpath("//li[contains(@class,'favourite')]")).getText()).isEqualTo("Mango");
        // Axes: from the label, go to the input that follows it.
        WebElement email = driver.findElement(By.xpath("//label[text()='Email']/following-sibling::input[1]"));
        assertThat(email.getDomAttribute("id")).isEqualTo("email");
        // Walk up: the form that contains the Sign up button.
        assertThat(driver.findElement(By.xpath("//button[.='Sign up']/ancestor::form")).getDomAttribute("id")).isEqualTo("signup");
    }

    @Test
    @DisplayName("findElements returns a list, findElement throws when nothing matches")
    void findElementsVersusFindElement() {
        List<WebElement> fruits = driver.findElements(By.cssSelector("#fruits li"));
        assertThat(fruits).extracting(WebElement::getText).containsExactly("Apple", "Mango", "Orange");

        // An empty list is how you check that something is absent, without an exception.
        assertThat(driver.findElements(By.id("does-not-exist"))).isEmpty();
        assertThatThrownBy(() -> driver.findElement(By.id("does-not-exist"))).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("search inside an element, not the whole page")
    void chainedSearch() {
        WebElement form = driver.findElement(By.id("signup"));
        assertThat(form.findElements(By.tagName("input"))).hasSize(2);
    }
}
