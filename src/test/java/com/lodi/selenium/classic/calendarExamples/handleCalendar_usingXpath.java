package com.lodi.selenium.classic.calendarExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Pick a date with one XPath that names the day: {@code //a[text()='28']}. The loop only prints
 * the cells. Topic 12 (forms, date fields); Firefox, as on the laptop.
 * Compare {@link handleCalendar_usingList}.
 *
 * <p>Checks that the field holds the 28th.
 *
 * <p>Dec 2026: the seleniumpractise blog page stopped showing its date field to the browser in the
 * live run. That page was jQuery UI's date picker demo, so the program now opens the demo itself,
 * {@code jqueryui.com/resources/demos/datepicker/default.html} ({@code -Dclassic.live=true}), with
 * the same {@code #datepicker} and {@code table.ui-datepicker-calendar}, or its local copy
 * ({@code site/classic/jqueryui/datepicker-default.html}, the default).
 */
public class handleCalendar_usingXpath {

    public static void main(String[] args) {
        WebDriver driver = new FirefoxDriver(Classic.firefoxOptions());
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/jqueryui/datepicker-default.html",
                    "https://jqueryui.com/resources/demos/datepicker/default.html"));

            // Click the date picker so the calendar shows
            driver.findElement(By.id("datepicker")).click();

            List<WebElement> allDates = driver.findElements(By.xpath("//table[@class='ui-datepicker-calendar']//td"));
            for (WebElement webElement : allDates) {
                System.out.println(webElement.getText());
            }

            // Click on date 28, or any other date
            driver.findElement(By.xpath("//a[text()='28']")).click();
            String picked = driver.findElement(By.id("datepicker")).getDomProperty("value");
            System.out.println("Picked: " + picked);
            Classic.check(picked != null && picked.contains("/28/"), "the field holds the 28th: " + picked);
        } finally {
            driver.quit();
        }
    }
}
