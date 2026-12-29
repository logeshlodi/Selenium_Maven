package io.github.logeshlodi.selenium.lesson27_bidi_network;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;

import io.github.logeshlodi.selenium.support.Browser;

/** Starts the configured browser (Chrome, Firefox or Edge) with WebDriver BiDi switched on. */
final class BiDiBrowser {

    private BiDiBrowser() {
    }

    static WebDriver start() {
        Browser browser = Browser.configured();
        AbstractDriverOptions<?> options = browser.options(Browser.headless());
        if (options instanceof ChromiumOptions<?> chromium) {
            chromium.enableBiDi();
        } else if (options instanceof FirefoxOptions firefox) {
            firefox.enableBiDi();
        }
        return browser.start(options);
    }
}
