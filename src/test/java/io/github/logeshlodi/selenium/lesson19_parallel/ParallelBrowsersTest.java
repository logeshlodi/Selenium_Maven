package io.github.logeshlodi.selenium.lesson19_parallel;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 19: parallel execution. These tests run at the same time, each with its own browser.
 *
 * <p>Parallel runs are safe only when tests share nothing: no static WebDriver, no shared test
 * account, no order between tests. The {@code BrowserExtension} starts one browser per test,
 * which is why this works. Older frameworks keep the driver in a {@code ThreadLocal} for the
 * same reason. The thread names in the log show the tests overlapping.
 *
 * <p>Parallel is switched on in junit-platform.properties; this class opts in with
 * {@code @Execution(CONCURRENT)}. Make every class concurrent for one run with
 * {@code ./mvnw test -Djunit.jupiter.execution.parallel.mode.default=concurrent}.
 */
@BrowserTest
@Execution(ExecutionMode.CONCURRENT)
@DisplayName("Topic 19: parallel execution")
class ParallelBrowsersTest {

    private static final Logger LOG = LoggerFactory.getLogger(ParallelBrowsersTest.class);

    @ParameterizedTest(name = "{0} has the title \"{1}\"")
    @CsvSource({
        "welcome.html, Welcome: Practice Travels",
        "tables.html,  Tables",
        "form.html,    Forms",
        "alerts.html,  Alerts"
    })
    @DisplayName("each page in its own browser")
    void pageTitles(String page, String title, WebDriver driver, PracticeSite site) {
        LOG.info("Opening {} on thread {}", page, Thread.currentThread().getName());
        driver.get(site.url(page));

        assertThat(driver.getTitle()).isEqualTo(title);
    }
}
