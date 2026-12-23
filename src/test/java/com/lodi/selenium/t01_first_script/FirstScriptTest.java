package com.lodi.selenium.t01_first_script;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

import com.lodi.selenium.support.BrowserTest;
import com.lodi.selenium.support.PracticeSite;

/**
 * Topic 1 as a test. A {@code main} method prints "Passed" or "Failed" and a person reads it;
 * a test fails the build by itself, runs on CI and shows up in the reports.
 *
 * <p>{@code @BrowserTest} starts a browser before the test and quits it after, even on failure.
 */
@BrowserTest
@DisplayName("Topic 1: first script")
class FirstScriptTest {

    @Test
    @Tag("smoke")
    @DisplayName("reads the title, URL and source of a page")
    void readsTitleUrlAndSource(WebDriver driver, PracticeSite site) {
        boolean passed = FirstScript.run(driver, site.url("welcome.html"), "Welcome: Practice Travels");

        assertThat(passed).as("title matches").isTrue();
        assertThat(driver.getCurrentUrl()).endsWith("/welcome.html");
        assertThat(driver.getPageSource()).contains("Practice Travels");
    }

    @Test
    @DisplayName("reports a wrong title as a failure")
    void reportsWrongTitle(WebDriver driver, PracticeSite site) {
        assertThat(FirstScript.run(driver, site.url("welcome.html"), "Welcome: Mercury Tours")).isFalse();
    }
}
