package com.lodi.selenium.classic.calendarExamples;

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
 * <p>Checks that the field holds the 28th. Runs on a local copy of the blog's date picker by
 * default; {@code -Dclassic.live=true} opens the blog.
 */
public class handleCalendar_usingXpath {

    public static void main(String[] args) {
        WebDriver driver = new FirefoxDriver(Classic.firefoxOptions());
        try {
            driver.get(Classic.page("classic/seleniumpractise/calendar.html",
                    "http://seleniumpractise.blogspot.com/2016/08/how-to-handle-calendar-in-selenium.html"));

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
