package io.github.logeshlodi.selenium.classic.webelements;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * A text area: type several lines, add to the end, read what it holds, and empty it with the
 * keyboard. Topic 12 (forms). Compare {@link TextFieldExample} (one-line fields) and
 * {@code lesson12_forms/FormsTest}.
 *
 * <p>What it teaches: a text area's text is its {@code value} property, not its {@code getText()}
 * (that is the text it had when the page loaded); {@code Keys.ENTER} starts a new line instead of
 * sending the form; {@code clear()} and {@code Keys.chord(Keys.CONTROL, "a")} then
 * {@code Keys.DELETE} are two ways to empty it.
 *
 * <p>Dec 2026 (control coverage): new program, for a control no classic program had. It uses the
 * text area of Selenium's own practice form, {@code www.selenium.dev/selenium/web/web-form.html}
 * ({@code -Dclassic.live=true}), or its local copy {@code site/classic/seleniumdev/web-form.html}
 * (the default), which got the same {@code my-textarea} field.
 */
public class TextAreaExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/seleniumdev/web-form.html", "https://www.selenium.dev/selenium/web/web-form.html"));
            WebElement area = driver.findElement(By.name("my-textarea"));
            Classic.checkEquals("textarea", area.getTagName(), "my-textarea is a text area");
            System.out.println("Visible rows: " + area.getDomAttribute("rows"));

            // Several lines: Keys.ENTER is a new line inside a text area
            area.clear();
            area.sendKeys("First line", Keys.ENTER, "Second line");
            Classic.checkEquals("First line\nSecond line", area.getDomProperty("value"), "two lines typed");

            // Add to the end: sendKeys types where the cursor is, which is the end after typing
            area.sendKeys(" - and more");
            Classic.check(area.getDomProperty("value").endsWith("Second line - and more"), "text added at the end");

            // getText() is the text in the HTML, not what was typed
            System.out.println("getText(): '" + area.getText() + "', value: '" + area.getDomProperty("value") + "'");

            // Empty it with the keyboard: select all, then delete
            area.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
            Classic.checkEquals("", area.getDomProperty("value"), "Control+A then Delete emptied it");

            // And with clear()
            area.sendKeys("Typed again");
            area.clear();
            Classic.checkEquals("", area.getDomProperty("value"), "clear() emptied it");
        } finally {
            driver.quit();
        }
    }
}
