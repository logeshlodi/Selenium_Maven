package com.lodi.selenium.classic.calendarExamples;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.lodi.selenium.classic.Classic;

/**
 * Pick a date in a two-month jQuery UI date picker by clicking: read the month titles, click
 * "Next" until the wanted month shows, then click the day. Topic 12 (forms, date fields).
 *
 * <p>Changed: the date was a fixed "31 October 2019", which a booking site no longer offers; it is
 * now two months from today. The recursion became a loop with a limit of 12 months, so a wrong
 * locator cannot loop forever, and the sleeps became explicit waits. The laptop's
 * "Status -- Passed/Failed" print is now a check that the search ran for the picked date.
 *
 * <p>SpiceJet has redesigned its site since, so the program runs on a local copy of the old form
 * by default ({@code site/classic/spicejet}, with the element ids from the laptop);
 * {@code -Dclassic.live=true} opens spicejet.com, where those ids may no longer match.
 * {@code t12_forms/FormsTest} fills an {@code <input type=date>} on the local practice site.
 */
public class handleCalendar_clickDatePicker {

    static WebDriver driver;
    static WebDriverWait wait;

    public static void main(String[] args) {
        driver = new ChromeDriver(Classic.chromeOptions());
        try {
            wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
            driver.get(Classic.page("classic/spicejet/index.html", "https://www.spicejet.com/"));
            driver.manage().window().maximize();

            // Enter Departure From
            driver.findElement(By.id("ctl00_mainContent_ddl_originStation1_CTXT")).clear();
            driver.findElement(By.id("ctl00_mainContent_ddl_originStation1_CTXT")).sendKeys("DEL");

            // Enter Arrival To
            driver.findElement(By.id("ctl00_mainContent_ddl_destinationStation1_CTXT")).clear();
            driver.findElement(By.id("ctl00_mainContent_ddl_destinationStation1_CTXT")).sendKeys("GOI");

            // For example "23 February 2027"
            String departDate = LocalDate.now().plusMonths(2)
                    .format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH));
            String[] departDateArr = departDate.split(" ");
            String monthYear = departDateArr[1] + " " + departDateArr[2];
            String day = departDateArr[0];
            selectDate(monthYear, day);

            // Click on the Find Flights button
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].click();", driver.findElement(By.name("ctl00$mainContent$btn_FindFlights")));

            boolean shown = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("availabilityTable0"))).isDisplayed();
            System.out.println(shown
                    ? "Status -- Passed | Available Flights are displayed successfully"
                    : "Status -- Failed | Available Flights are not displayed");
            Classic.check(shown, "the available flights are shown");
            if (!Classic.live()) {
                Classic.checkEquals("Flights on " + departDate, driver.findElement(By.id("flight-summary")).getText(),
                        "the search ran for the picked date");
            }
        } finally {
            driver.quit();
        }
    }

    private static void selectDate(String monthYear, String day) {
        for (int attempt = 0; attempt < 12; attempt++) {
            List<WebElement> titles = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                    By.xpath("//div[@id='ui-datepicker-div']//div[@class='ui-datepicker-title']")));
            for (int i = 0; i < titles.size(); i++) {
                if (titles.get(i).getText().equals(monthYear)) {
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
