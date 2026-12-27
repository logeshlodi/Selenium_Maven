package io.github.logeshlodi.selenium.classic.calendars;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Fill a date-time field by typing, without opening any picker: the browser's own
 * {@code datetime-local} control takes the digits and Tab moves to the time part.
 * Topic 12 (forms, date fields), the same idea as {@code lesson12_forms/FormsTest}.
 *
 * <p>The digits go in the order the browser shows the parts, which depends on its language: the
 * laptop typed {@code 25092013} (day, month, year, as in India). The program now asks the browser
 * for its order and its clock (12 or 24 hours) and types the same date, 25 September 2013 at
 * 14:45, in that order, then checks the field's value. Runs on a local copy of Guru99's field by
 * default ({@code site/classic/guru99}); {@code -Dclassic.live=true} opens demo.guru99.com.
 */
public class DatePickerSendKeysExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
            driver.get(Classic.page("classic/guru99/test.html", "https://demo.guru99.com/test/"));

            // Find the date time picker control
            WebElement dateBox = driver.findElement(By.xpath("//form//input[@name='bdaytime']"));

            // The order of day, month and year, and the clock, in this browser's language
            @SuppressWarnings("unchecked")
            List<String> order = (List<String>) ((JavascriptExecutor) driver).executeScript(
                    "return new Intl.DateTimeFormat(navigator.language).formatToParts(new Date(2013, 8, 25))"
                            + ".filter(p => ['day', 'month', 'year'].includes(p.type)).map(p => p.type)");
            boolean twelveHours = Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript(
                    "return new Intl.DateTimeFormat(navigator.language, {hour: 'numeric'}).resolvedOptions().hour12 === true"));
            Map<String, String> parts = Map.of("day", "25", "month", "09", "year", "2013");
            String date = order.stream().map(parts::get).reduce("", String::concat);
            System.out.println("This browser shows " + order + (twelveHours ? ", 12-hour clock" : ", 24-hour clock"));

            // Fill the date (day, month, year in the order the browser shows them)
            dateBox.sendKeys(date);
            // Press Tab to move the focus to the time part
            dateBox.sendKeys(Keys.TAB);
            // Fill the time as 02:45 PM
            dateBox.sendKeys(twelveHours ? "0245PM" : "1445");

            String value = dateBox.getDomProperty("value");
            System.out.println("Value: " + value);
            Classic.checkEquals("2013-09-25T14:45", value, "the typed date and time");
        } finally {
            driver.quit();
        }
    }
}
