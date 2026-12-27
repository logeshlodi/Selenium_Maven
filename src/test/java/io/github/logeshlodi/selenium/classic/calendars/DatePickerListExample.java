package io.github.logeshlodi.selenium.classic.calendars;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Pick a date by reading every day cell into a {@code List} and clicking the one whose text is
 * "28". Topic 12 (forms, date fields). Runs on Firefox, as on the laptop; Selenium Manager finds
 * geckodriver, so the commented {@code webdriver.firefox.marionette} path is gone.
 * Compare {@link DatePickerXpathExample} (one XPath for the day) and
 * {@link DatePickerSendKeysExample} (type the date).
 *
 * <p>Checks that the field holds the 28th.
 *
 * <p>Dec 2026: the seleniumpractise blog page stopped showing its date field to the browser in the
 * live run. That page was jQuery UI's date picker demo, so the program now opens the demo itself,
 * {@code jqueryui.com/resources/demos/datepicker/default.html} ({@code -Dclassic.live=true}), with
 * the same {@code #datepicker} and {@code table.ui-datepicker-calendar}, or its local copy
 * ({@code site/classic/jqueryui/datepicker-default.html}, the default).
 */
public class DatePickerListExample {

    public static void main(String[] args) {
        WebDriver driver = new FirefoxDriver(Classic.firefoxOptions());
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/jqueryui/datepicker-default.html",
                    "https://jqueryui.com/resources/demos/datepicker/default.html"));

            // Click the date picker so the calendar shows
            driver.findElement(By.id("datepicker")).click();

            // All day cells in the calendar
            List<WebElement> allDates = driver.findElements(By.xpath("//table[@class='ui-datepicker-calendar']//td"));

            // Click the cell whose text is 28
            for (WebElement dateCell : allDates) {
                if (dateCell.getText().equalsIgnoreCase("28")) {
                    dateCell.click();
                    break;
                }
            }
            String picked = driver.findElement(By.id("datepicker")).getDomProperty("value");
            System.out.println("Picked: " + picked);
            Classic.check(picked != null && picked.contains("/28/"), "the field holds the 28th: " + picked);
        } finally {
            driver.quit();
        }
    }
}
