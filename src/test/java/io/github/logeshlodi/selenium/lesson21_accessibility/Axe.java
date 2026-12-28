package io.github.logeshlodi.selenium.lesson21_accessibility;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/**
 * Runs the axe-core accessibility engine in the open page and returns what it found.
 *
 * <p>axe-core is a JavaScript library: the test injects it into the page with
 * {@code executeScript}, then calls {@code axe.run()} with {@code executeAsyncScript}, which waits
 * until the script calls Selenium's callback (the last argument). The library comes from the
 * {@code org.webjars.npm:axe-core} jar, so there is no download at run time and no extra
 * Selenium wrapper with its own Selenium version.
 *
 * <p>Only the WCAG A and AA rules run here, the level most companies and laws ask for.
 */
final class Axe {

    private static final String SCRIPT = loadScript();

    private Axe() {
    }

    /** One broken rule, such as {@code image-alt}, and how many elements on the page break it. */
    record Violation(String rule, String impact, int elements) {
    }

    @SuppressWarnings("unchecked")
    static List<Violation> scan(WebDriver driver) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript(SCRIPT);
        Map<String, Object> results = (Map<String, Object>) js.executeAsyncScript("""
                const done = arguments[arguments.length - 1];
                axe.run(document, { runOnly: { type: 'tag', values: ['wcag2a', 'wcag2aa'] } })
                   .then(results => done({ violations: results.violations }))
                   .catch(error => done({ error: String(error) }));
                """);
        if (results.containsKey("error")) {
            throw new IllegalStateException("axe-core failed: " + results.get("error"));
        }
        return ((List<Map<String, Object>>) results.get("violations")).stream()
                .map(v -> new Violation((String) v.get("id"), (String) v.get("impact"), ((List<?>) v.get("nodes")).size()))
                .toList();
    }

    private static String loadScript() {
        String version = "4.14.0"; // keep in step with axe.core.version in pom.xml
        String path = "/META-INF/resources/webjars/axe-core/" + version + "/axe.min.js";
        try (InputStream in = Axe.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException(path + " is missing; is the axe-core webjar on the test class path?");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
