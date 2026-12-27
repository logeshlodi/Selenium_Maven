package io.github.logeshlodi.selenium.lesson12_forms;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 12: forms. Text fields, text areas, drop-downs with {@link Select}, multi-selects,
 * radio buttons, check boxes, date fields and the browser's own validation.
 */
@BrowserTest
@DisplayName("Topic 12: forms")
class FormsTest {

    private WebDriver driver;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        driver.get(site.url("form.html"));
    }

    @Test
    @DisplayName("fill and submit the whole form")
    void fillAndSubmit() {
        driver.findElement(By.id("full-name")).sendKeys("Logesh V");
        driver.findElement(By.id("about")).sendKeys("QA automation engineer");

        Select country = new Select(driver.findElement(By.id("country")));
        country.selectByVisibleText("India");
        assertThat(country.getFirstSelectedOption().getDomProperty("value")).isEqualTo("IN");

        Select skills = new Select(driver.findElement(By.id("skills")));
        assertThat(skills.isMultiple()).isTrue();
        skills.selectByVisibleText("Java");
        skills.selectByVisibleText("Selenium");
        skills.selectByVisibleText("SQL");
        skills.deselectByVisibleText("SQL");

        WebElement senior = driver.findElement(By.cssSelector("input[name='experience'][value='senior']"));
        senior.click();
        assertThat(senior.isSelected()).isTrue();

        WebElement remote = driver.findElement(By.id("remote"));
        if (!remote.isSelected()) { // click() toggles, so check first
            remote.click();
        }

        // Date fields look different in each browser and locale, so typing "15/01/2027" works in
        // one and not another. Setting the ISO value (yyyy-MM-dd) the field stores is reliable.
        setValue(driver.findElement(By.id("start-date")), "2027-01-15");

        driver.findElement(By.id("register")).click();

        String summary = new WebDriverWait(driver, Duration.ofSeconds(3))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("summary"))).getText();
        assertThat(summary).contains(
                "Name: Logesh V", "Country: IN", "Skills: Java, Selenium", "Experience: senior",
                "Remote: yes", "Start: 2027-01-15");
    }

    @Test
    @DisplayName("select by value and by index, and read all options")
    void selectOptions() {
        Select country = new Select(driver.findElement(By.id("country")));
        assertThat(country.getOptions()).extracting(WebElement::getText)
                .containsExactly("Choose a country", "India", "Singapore", "United Kingdom");

        country.selectByValue("SG");
        assertThat(country.getFirstSelectedOption().getText()).isEqualTo("Singapore");

        country.selectByIndex(3);
        assertThat(country.getFirstSelectedOption().getText()).isEqualTo("United Kingdom");
    }

    @Test
    @DisplayName("a required field stops the submit and the browser explains why")
    void requiredField() {
        driver.findElement(By.id("register")).click();

        WebElement name = driver.findElement(By.id("full-name"));
        assertThat(driver.findElement(By.id("summary")).isDisplayed()).isFalse();
        assertThat(name.getDomProperty("validationMessage")).isNotBlank();
    }

    private void setValue(WebElement field, String value) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));", field, value);
    }
}
