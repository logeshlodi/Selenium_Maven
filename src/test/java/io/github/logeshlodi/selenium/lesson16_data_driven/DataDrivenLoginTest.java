package io.github.logeshlodi.selenium.lesson16_data_driven;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 16: data-driven testing. One test method, many rows of data, one report line per row.
 *
 * <p>JUnit reads the data itself: {@code @CsvFileSource} from a file in src/test/resources,
 * {@code @MethodSource} from Java code (handy for generated data or objects). Excel files with
 * Apache POI are still common in older frameworks (see the DataDriven_UsingApachePOI
 * repository); CSV is easier to review in a pull request.
 *
 * <p>Test data here is made up. Real passwords never go into test data files: read them from
 * environment variables or the CI secret store.
 */
@BrowserTest
@DisplayName("Topic 16: data-driven login")
class DataDrivenLoginTest {

    /** One row of test data as a record: named fields instead of positions. */
    record Login(String username, String password, String expected) {
        @Override
        public String toString() {
            return "'" + username + "' / '" + password + "'";
        }
    }

    @ParameterizedTest(name = "[{index}] {0} / {1} -> {2}")
    @CsvFileSource(resources = "/data/logins.csv", numLinesToSkip = 1)
    @DisplayName("from a CSV file")
    void fromCsvFile(String username, String password, String expected, WebDriver driver, PracticeSite site) {
        assertThat(logIn(driver, site, username, password)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("logins")
    @DisplayName("from a method that returns records")
    void fromMethod(Login login, WebDriver driver, PracticeSite site) {
        assertThat(logIn(driver, site, login.username(), login.password())).isEqualTo(login.expected());
    }

    static Stream<Login> logins() {
        return Stream.of(
                new Login("student", "Password123", "Welcome, student"),
                new Login("STUDENT", "Password123", "Your username is invalid!"));
    }

    /** Logs in and returns the message the user sees: the welcome heading or the error. */
    private static String logIn(WebDriver driver, PracticeSite site, String username, String password) {
        driver.get(site.url("login.html"));
        driver.findElement(By.id("username")).sendKeys(username == null ? "" : username);
        driver.findElement(By.id("password")).sendKeys(password == null ? "" : password);
        driver.findElement(By.id("submit")).click();

        // A successful login moves to another page, so elements found a moment ago can go stale.
        return new WebDriverWait(driver, Duration.ofSeconds(5))
                .ignoring(StaleElementReferenceException.class)
                .until(webDriver -> {
                    for (WebElement message : webDriver.findElements(By.cssSelector("#flash, #welcome"))) {
                        if (message.isDisplayed() && !message.getText().isBlank()) {
                            return message.getText();
                        }
                    }
                    return null;
                });
    }
}
