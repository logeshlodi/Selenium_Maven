package com.lodi.selenium.classic.calendarExamples;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;

/**
 * Pick a date with one XPath that names the day: {@code //a[text()='28']}. The loop only prints
 * the cells. Topic 12 (forms, date fields); Firefox, as on the laptop.
 * Compare {@link handleCalendar_usingList}.
 */
public class handleCalendar_usingXpath {

    public static void main(String[] args) {
        WebDriver driver = new FirefoxDriver();
        try {
            driver.get("http://seleniumpractise.blogspot.com/2016/08/how-to-handle-calendar-in-selenium.html");

            // Click the date picker so the calendar shows
            driver.findElement(By.id("datepicker")).click();

            List<WebElement> allDates = driver.findElements(By.xpath("//table[@class='ui-datepicker-calendar']//td"));
            for (WebElement webElement : allDates) {
                System.out.println(webElement.getText());
            }

            // Click on date 28, or any other date
            driver.findElement(By.xpath("//a[text()='28']")).click();
            System.out.println("Picked: " + driver.findElement(By.id("datepicker")).getDomProperty("value"));
        } finally {
            driver.quit();
        }
    }
}
