package com.lodi.selenium.classic.calendarExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Fill a date-time field by typing, without opening any picker: the browser's own
 * {@code datetime-local} control takes the digits and Tab moves to the time part.
 * Topic 12 (forms, date fields), the same idea as {@code t12_forms/FormsTest}.
 */
public class handleCalendar_usingSendKeys {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
            driver.get("https://demo.guru99.com/test/");

            // Find the date time picker control
            WebElement dateBox = driver.findElement(By.xpath("//form//input[@name='bdaytime']"));

            // Fill the date (day, month, year in the order the browser shows them)
            dateBox.sendKeys("25092013");
            // Press Tab to move the focus to the time part
            dateBox.sendKeys(Keys.TAB);
            // Fill the time as 02:45 PM
            dateBox.sendKeys("0245PM");

            System.out.println("Value: " + dateBox.getDomProperty("value"));
        } finally {
            driver.quit();
        }
    }
}
