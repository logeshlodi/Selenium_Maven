package io.github.logeshlodi.selenium.classic.shadowdom;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Shadow DOM the classic way: get a host's shadow root with {@code getShadowRoot()} (Selenium 4),
 * search inside it with CSS, and compare with the light DOM and with JavaScript. Topic 10 (Shadow
 * DOM), which had no classic program; the tested version is {@code lesson10_shadow_dom}.
 *
 * <p>Part 1 clicks a check box that exists only inside a custom element's shadow root. The page
 * also puts a check box in the element's light DOM, which is never drawn (the shadow root has no
 * slot for it), so the program shows that {@code driver.findElement} finds the wrong one. Part 2
 * reads a slot: the text a page puts into a component from outside.
 *
 * <p>Checks the check box's state before and after the click, that the light-DOM box is not
 * displayed, and the slotted text, read two ways.
 *
 * <p>Dec 2026 (control coverage): new program. Live pages ({@code -Dclassic.live=true}):
 * {@code www.selenium.dev/selenium/web/shadowRootPage.html} (Selenium's own test page) and
 * {@code the-internet.herokuapp.com/shadowdom}; local copies (the default) in
 * {@code site/classic/seleniumdev} and {@code site/classic/theinternet}. Shadow roots need
 * CSS selectors: XPath does not work inside them.
 */
public class ShadowRootExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;

            // Part 1: a check box inside a shadow root
            driver.get(Classic.page("classic/seleniumdev/shadowRootPage.html", "https://www.selenium.dev/selenium/web/shadowRootPage.html"));
            WebElement host = driver.findElement(By.cssSelector("custom-checkbox-element"));
            SearchContext shadowRoot = host.getShadowRoot();
            WebElement shadowBox = shadowRoot.findElement(By.cssSelector("input[type='checkbox']"));
            Classic.check(shadowBox.isDisplayed() && !shadowBox.isSelected(), "the check box in the shadow root is shown and not ticked");
            shadowBox.click();
            Classic.check(shadowBox.isSelected(), "clicking it ticked it");

            // A normal search from the page only sees the light DOM: a box that is never drawn
            WebElement lightBox = driver.findElement(By.cssSelector("custom-checkbox-element input"));
            Classic.check(!lightBox.isDisplayed(), "driver.findElement found the light-DOM box, which is not displayed");

            // The JavaScript way, from before Selenium 4
            Boolean ticked = (Boolean) js.executeScript(
                    "return arguments[0].shadowRoot.querySelector('input').checked;", host);
            Classic.check(Boolean.TRUE.equals(ticked), "JavaScript through shadowRoot sees the same ticked box");

            // Part 2: a slot, filled from outside the component
            driver.get(Classic.page("classic/theinternet/shadowdom.html", "https://the-internet.herokuapp.com/shadowdom"));
            List<WebElement> paragraphs = driver.findElements(By.tagName("my-paragraph"));
            Classic.checkEquals(2, paragraphs.size(), "two my-paragraph components");
            WebElement slot = paragraphs.getFirst().getShadowRoot().findElement(By.cssSelector("slot[name='my-text']"));
            String slotted = (String) js.executeScript(
                    "return arguments[0].assignedNodes().map(node => node.textContent.trim()).join(' ');", slot);
            Classic.checkEquals("Let's have some different text!", slotted, "the slot shows the text the page put in");
            String fromLightDom = paragraphs.getFirst().findElement(By.cssSelector("[slot='my-text']")).getText();
            Classic.checkEquals(slotted, fromLightDom, "the same text, read from the light DOM");
        } finally {
            driver.quit();
        }
    }
}
