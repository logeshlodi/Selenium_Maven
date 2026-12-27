package io.github.logeshlodi.selenium.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * The browser factory without a browser: it only builds options, so it runs anywhere,
 * also with {@code -Pno-browser}. Test the framework code, not only the pages.
 */
@DisplayName("Browser factory")
class BrowserFactoryTest {

    @ParameterizedTest(name = "\"{0}\" is a known browser")
    @ValueSource(strings = {"chrome", "Firefox", " EDGE "})
    void knowsBrowserNamesInAnyCase(String name) {
        assertThat(Browser.fromName(name)).isNotNull();
    }

    @Test
    @DisplayName("rejects an unknown browser with a helpful message")
    void rejectsUnknownBrowser() {
        assertThatThrownBy(() -> Browser.fromName("safari-beta"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Use chrome, firefox or edge");
    }

    @Test
    @DisplayName("adds the headless argument only when asked")
    void headlessIsAnOption() {
        assertThat(((ChromeOptions) Browser.CHROME.options(true)).asMap().toString()).contains("--headless=new");
        assertThat(((ChromeOptions) Browser.CHROME.options(false)).asMap().toString()).doesNotContain("--headless");
    }

    @Test
    @DisplayName("a system property wins over the default")
    void systemPropertyWins() {
        System.setProperty("practice.setting", "from-property");
        try {
            assertThat(Settings.get("practice.setting", "PRACTICE_SETTING_NOT_SET", "fallback")).isEqualTo("from-property");
        } finally {
            System.clearProperty("practice.setting");
        }
        assertThat(Settings.get("practice.setting", "PRACTICE_SETTING_NOT_SET", "fallback")).isEqualTo("fallback");
    }
}
