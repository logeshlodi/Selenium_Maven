package io.github.logeshlodi.selenium.classic.webelements;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Text fields: type, append and press Tab, read the current text, clear, and check whether a
 * field is enabled. Topic 12 (forms) and topic 3 (state).
 *
 * <p>Changed: {@code getAttribute("value")} became {@code getDomProperty("value")}, which reads
 * what the field holds now (the attribute is only the value the page started with). The e-mail is
 * an example address. Fixed: the laptop asked the label "Confirm that edit field is disabled"
 * whether it was enabled, and a label always is; the program asks the field after the heading.
 * Each step is checked.
 *
 * <p>Dec 2026: LeafGround replaced {@code pages/Edit.html} with {@code input.xhtml}, which has the
 * same tasks. Its ids are made up by the page framework ({@code j_idt88:j_idt99}) and can change,
 * so each field is found from the heading above it:
 * {@code //h5[starts-with(normalize-space(),'Clear the typed text')]/following::input[1]}.
 * Runs on a local copy of that page by default ({@code site/classic/leafground/input.html});
 * {@code -Dclassic.live=true} opens www.leafground.com/input.xhtml.
 */
public class TextFieldExample {

    /** The first field after the {@code <h5>} heading that starts with the given words. */
    static By fieldAfter(String heading) {
        return By.xpath("//h5[starts-with(normalize-space(),'" + heading + "')]/following::input[1]");
    }

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/leafground/input.html", "https://www.leafground.com/input.xhtml"));

            // Type an e-mail and press Tab: the focus moves to the next field
            WebElement email = driver.findElement(fieldAfter("Type email and Tab"));
            email.sendKeys("learner@example.com" + Keys.TAB);
            Classic.checkEquals("learner@example.com", email.getDomProperty("value"), "the e-mail was typed");
            Classic.check(!email.equals(driver.switchTo().activeElement()), "Tab moved the focus to the next element");

            // Append to the text that is there
            WebElement appendText = driver.findElement(fieldAfter("Append Country to this City"));
            appendText.sendKeys(" India" + Keys.TAB);
            Classic.checkEquals("Chennai India", appendText.getDomProperty("value"), "the country was appended");

            WebElement retrieveTextField = driver.findElement(fieldAfter("Retrieve the typed text"));
            System.out.println("Get the Text in Textbox : " + retrieveTextField.getDomProperty("value"));
            Classic.checkEquals("My learning is superb so far.", retrieveTextField.getDomProperty("value"), "the default text");

            WebElement clearTextField = driver.findElement(fieldAfter("Clear the typed text"));
            clearTextField.clear();
            Classic.checkEquals("", clearTextField.getDomProperty("value"), "the field was cleared");

            WebElement disabledTextField = driver.findElement(fieldAfter("Verify if text box is disabled"));
            System.out.println("Text Disable is : " + disabledTextField.isEnabled());
            Classic.check(!disabledTextField.isEnabled(), "the field after 'Verify if text box is disabled' is disabled");
        } finally {
            driver.quit();
        }
    }
}
