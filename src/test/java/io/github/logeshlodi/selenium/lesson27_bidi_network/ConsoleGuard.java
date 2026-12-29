package io.github.logeshlodi.selenium.lesson27_bidi_network;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.log.LogLevel;
import org.openqa.selenium.bidi.module.LogInspector;

/**
 * Collects what a user never sees but a developer must: {@code console.error(...)} calls and
 * uncaught JavaScript exceptions. Open it before the test opens the page, then call
 * {@link #assertNoErrors()} at the end. {@code console.log}, {@code info} and {@code warn} are
 * ignored, because pages and their libraries print those all the time.
 *
 * <p>Many teams run a check like this in an {@code @AfterEach} or a JUnit extension for every UI
 * test, with an allow-list for known third-party noise.
 */
public final class ConsoleGuard implements AutoCloseable {

    private final LogInspector logs;
    private final List<String> errors = new CopyOnWriteArrayList<>();

    public ConsoleGuard(WebDriver driver) {
        logs = new LogInspector(driver);
        logs.onConsoleEntry(entry -> {
            if (entry.getLevel() == LogLevel.ERROR) {
                errors.add("console.error: " + entry.getText());
            }
        });
        logs.onJavaScriptException(exception -> errors.add("JavaScript exception: " + exception.getText()));
    }

    /** Every console error and JavaScript exception seen so far, oldest first. */
    public List<String> errors() {
        return List.copyOf(errors);
    }

    /** Fails with every error in the message, so the report shows what the page printed. */
    public void assertNoErrors() {
        if (!errors.isEmpty()) {
            throw new AssertionError("The page logged " + errors.size() + " error(s):\n  " + String.join("\n  ", errors));
        }
    }

    @Override
    public void close() {
        logs.close();
    }
}
