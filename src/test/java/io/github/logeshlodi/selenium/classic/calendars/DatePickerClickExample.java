package com.lodi.selenium.classic.calendarExamples;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.lodi.selenium.classic.Classic;

/**
 * Pick a date in a multi-month jQuery UI date picker by clicking: read the month titles, click
 * "Next" until the wanted month shows, then click the day. Topic 12 (forms, date fields).
 *
 * <p>Changed: the date was a fixed "31 October 2019", which a booking site no longer offers; it is
 * now four months from today, so the program has to click "Next". The recursion became a loop with
 * a limit of 12 months, so a wrong locator cannot loop forever, and the sleeps became explicit
 * waits. The laptop's "Status -- Passed/Failed" print is now a check that the field holds the
 * picked date.
 *
 * <p>Dec 2026: SpiceJet redesigned its site and its jQuery UI date picker is gone, so the
 * departure and arrival fields of the laptop's form have no live page any more. The picker part,
 * which is what this program teaches, now runs on jQuery UI's own multi-month demo,
 * {@code jqueryui.com/resources/demos/datepicker/multiple-calendars.html}
 * ({@code -Dclassic.live=true}), with the same markup the laptop's XPaths were written for
 * ({@code #ui-datepicker-div}, {@code .ui-datepicker-group}, {@code .ui-datepicker-title},
 * {@code a[@title='Next']}). The default is a local copy ({@code site/classic/jqueryui}).
 * {@code t12_forms/FormsTest} fills an {@code <input type=date>} on the local practice site.
 */
public class handleCalendar_clickDatePicker {

    static WebDriver driver;
    static WebDriverWait wait;

    public static void main(String[] args) {
        driver = new ChromeDriver(Classic.chromeOptions());
        try {
            wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/jqueryui/datepicker-multiple.html",
                    "https://jqueryui.com/resources/demos/datepicker/multiple-calendars.html"));
            driver.manage().window().maximize();

            // Open the picker: it shows three months, starting with this one
            WebElement dateField = driver.findElement(By.id("datepicker"));
            dateField.click();

            // For example "23 April 2027"
            LocalDate wanted = LocalDate.now().plusMonths(4);
            String departDate = wanted.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH));
            String[] departDateArr = departDate.split(" ");
            String monthYear = departDateArr[1] + " " + departDateArr[2];
            String day = departDateArr[0];
            selectDate(monthYear, day);

            String picked = dateField.getDomProperty("value");
            String expected = wanted.format(DateTimeFormatter.ofPattern("MM/dd/yyyy", Locale.ENGLISH));
            boolean shown = expected.equals(picked);
            System.out.println(shown
                    ? "Status -- Passed | " + departDate + " is in the field: " + picked
                    : "Status -- Failed | the field holds " + picked);
            Classic.checkEquals(expected, picked, "the field holds the picked date " + departDate);
        } finally {
            driver.quit();
        }
    }

    private static void selectDate(String monthYear, String day) {
        for (int attempt = 0; attempt < 12; attempt++) {
            List<WebElement> titles = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                    By.xpath("//div[@id='ui-datepicker-div']//div[@class='ui-datepicker-title']")));
            for (int i = 0; i < titles.size(); i++) {
                if (titles.get(i).getText().replace('\u00a0', ' ').strip().equals(monthYear)) {
                    List<WebElement> days = driver.findElements(By.xpath(
                            "//div[@id='ui-datepicker-div']//div[contains(@class,'ui-datepicker-group')][" + (i + 1)
                                    + "]/table/tbody/tr/td/a"));
                    for (WebElement d : days) {
                        if (d.getText().equals(day)) {
                            d.click();
                            return;
                        }
                    }
                }
            }
            WebElement firstTitle = titles.get(0);
            driver.findElement(By.xpath("//a[@title='Next']")).click();
            // The picker redraws its months after "Next"
            wait.until(ExpectedConditions.stalenessOf(firstTitle));
        }
        throw new IllegalStateException(monthYear + " not found within 12 months");
    }
}
