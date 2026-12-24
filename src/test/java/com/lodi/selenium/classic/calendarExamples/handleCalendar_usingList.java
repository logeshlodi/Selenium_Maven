package com.lodi.selenium.classic.calendarExamples;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Pick a date by reading every day cell into a {@code List} and clicking the one whose text is
 * "28". Topic 12 (forms, date fields). Runs on Firefox, as on the laptop; Selenium Manager finds
 * geckodriver, so the commented {@code webdriver.firefox.marionette} path is gone.
 * Compare {@link handleCalendar_usingXpath} (one XPath for the day) and
 * {@link handleCalendar_usingSendKeys} (type the date).
 *
 * <p>Checks that the field holds the 28th. Runs on a local copy of the blog's date picker by
 * default ({@code site/classic/seleniumpractise}); {@code -Dclassic.live=true} opens the blog.
 */
public class handleCalendar_usingList {

    public static void main(String[] args) {
        WebDriver driver = new FirefoxDriver(Classic.firefoxOptions());
        try {
            driver.get(Classic.page("classic/seleniumpractise/calendar.html",
                    "http://seleniumpractise.blogspot.com/2016/08/how-to-handle-calendar-in-selenium.html"));

            // Click the date picker so the calendar shows
            driver.findElement(By.id("datepicker")).click();

            // All day cells in the calendar
            List<WebElement> allDates = driver.findElements(By.xpath("//table[@class='ui-datepicker-calendar']//td"));

            // Click the cell whose text is 28
            for (WebElement ele : allDates) {
                if (ele.getText().equalsIgnoreCase("28")) {
                    ele.click();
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
