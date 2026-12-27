package io.github.logeshlodi.selenium.support;

import java.util.Locale;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;

/**
 * The browsers the examples support, and how to start each one: a small Factory.
 *
 * <p>Choose with {@code -Dbrowser=firefox} or the {@code BROWSER} environment variable, and
 * {@code -Dheadless=false} (or {@code HEADLESS=false}) to watch the browser.
 *
 * <p>What replaced the old setup, and why:
 * <ul>
 *   <li>No {@code System.setProperty("webdriver.chrome.driver", "E:\\...")}: a path to one
 *       laptop's drive breaks on every other machine. Selenium Manager, built into Selenium
 *       since 4.6, finds or downloads the driver that matches the installed browser.</li>
 *   <li>No WebDriverManager: it did the same job before Selenium Manager existed.</li>
 *   <li>Options classes ({@code ChromeOptions}) instead of {@code DesiredCapabilities}: they are
 *       type safe and are what Selenium 4 documents.</li>
 * </ul>
 */
public enum Browser {
    CHROME {
        @Override
        public ChromeOptions options(boolean headless) {
            ChromeOptions options = new ChromeOptions();
            if (headless) {
                options.addArguments("--headless=new");
            }
            options.addArguments("--window-size=1280,900");
            return options;
        }

        @Override
        public WebDriver start(AbstractDriverOptions<?> options) {
            return new ChromeDriver((ChromeOptions) options);
        }
    },
    FIREFOX {
        @Override
        public FirefoxOptions options(boolean headless) {
            FirefoxOptions options = new FirefoxOptions();
            if (headless) {
                options.addArguments("-headless");
            }
            options.addArguments("-width=1280", "-height=900");
            return options;
        }

        @Override
        public WebDriver start(AbstractDriverOptions<?> options) {
            return new FirefoxDriver((FirefoxOptions) options);
        }
    },
    EDGE {
        @Override
        public EdgeOptions options(boolean headless) {
            EdgeOptions options = new EdgeOptions();
            if (headless) {
                options.addArguments("--headless=new");
            }
            options.addArguments("--window-size=1280,900");
            return options;
        }

        @Override
        public WebDriver start(AbstractDriverOptions<?> options) {
            return new EdgeDriver((EdgeOptions) options);
        }
    };

    /** Default options for this browser. Change them before {@link #start} for special cases. */
    public abstract AbstractDriverOptions<?> options(boolean headless);

    /** Starts the browser with the given options (made by {@link #options} of the same browser). */
    public abstract WebDriver start(AbstractDriverOptions<?> options);

    /** The browser chosen by {@code -Dbrowser} or {@code BROWSER}; Chrome when neither is set. */
    public static Browser configured() {
        return fromName(Settings.get("browser", "BROWSER", "chrome"));
    }

    /** Headless unless {@code -Dheadless=false} or {@code HEADLESS=false}. */
    public static boolean headless() {
        return headless(true);
    }

    /** Like {@link #headless()}, with your own default when nothing is set. */
    public static boolean headless(boolean fallback) {
        return Boolean.parseBoolean(Settings.get("headless", "HEADLESS", Boolean.toString(fallback)));
    }

    /** Starts the configured browser with its default options. */
    public static WebDriver startConfigured() {
        Browser browser = configured();
        return browser.start(browser.options(headless()));
    }

    public static Browser fromName(String name) {
        try {
            return valueOf(name.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown browser '" + name + "'. Use chrome, firefox or edge.", e);
        }
    }
}
