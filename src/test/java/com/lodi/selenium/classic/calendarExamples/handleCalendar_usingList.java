package com.lodi.selenium.classic.calendarExamples;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;

/**
 * Pick a date by reading every day cell into a {@code List} and clicking the one whose text is
 * "28". Topic 12 (forms, date fields). Runs on Firefox, as on the laptop; Selenium Manager finds
 * geckodriver, so the commented {@code webdriver.firefox.marionette} path is gone.
 * Compare {@link handleCalendar_usingXpath} (one XPath for the day) and
 * {@link handleCalendar_usingSendKeys} (type the date).
 */
public class handleCalendar_usingList {

    public static void main(String[] args) {
        WebDriver driver = new FirefoxDriver();
        try {
            driver.get("http://seleniumpractise.blogspot.com/2016/08/how-to-handle-calendar-in-selenium.html");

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
            System.out.println("Picked: " + driver.findElement(By.id("datepicker")).getDomProperty("value"));
        } finally {
            driver.quit();
        }
    }
}
