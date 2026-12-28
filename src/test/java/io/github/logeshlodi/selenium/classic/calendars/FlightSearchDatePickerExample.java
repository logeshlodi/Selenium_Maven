package io.github.logeshlodi.selenium.classic.calendars;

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

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * The whole flight-search flow of the laptop's {@code handleCalendar_clickDatePicker}: type the
 * departure and arrival cities, pick the departure date in a two-month date picker by clicking
 * "Next" until the month shows, press "Search" with JavaScript, and check that the table of
 * available flights is displayed. Topic 12 (forms, date fields); topic 9 for the JavaScript click.
 *
 * <p>Restored from the old version (December 2026). {@link DatePickerClickExample} kept only the
 * picker part of that program, because SpiceJet's old booking form is gone; this program brings
 * back the rest of the flow. It runs on a local practice page
 * ({@code site/classic/spicejet/flight-search.html}) with the ids and names the laptop's locators
 * were written for ({@code ctl00_mainContent_ddl_originStation1_CTXT},
 * {@code ctl00$mainContent$btn_FindFlights}, {@code availabilityTable0}...), in every mode, also
 * with {@code -Dclassic.live=true}: there is no live page with this form any more.
 *
 * <p>Changed from the laptop: the fixed date "31 October 2019" is now three months from today;
 * the recursion became a loop of at most 12 months; the sleeps became explicit waits; the
 * "Status -- Passed/Failed" print is also a check.
 */
public class FlightSearchDatePickerExample {

    static WebDriver driver;
    static WebDriverWait wait;

    public static void main(String[] args) {
        driver = new ChromeDriver(Classic.chromeOptions());
        try {
            wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.localUrl("classic/spicejet/flight-search.html"));
            driver.manage().window().maximize();

            // Enter Departure From
            driver.findElement(By.id("ctl00_mainContent_ddl_originStation1_CTXT")).clear();
            driver.findElement(By.id("ctl00_mainContent_ddl_originStation1_CTXT")).sendKeys("DEL");

            // Enter Arrival To: the date picker opens by itself after this
            driver.findElement(By.id("ctl00_mainContent_ddl_destinationStation1_CTXT")).clear();
            driver.findElement(By.id("ctl00_mainContent_ddl_destinationStation1_CTXT")).sendKeys("GOI");

            // For example "28 March 2027"
            LocalDate wanted = LocalDate.now().plusMonths(3);
            String departDate = wanted.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH));
            String[] departDateParts = departDate.split(" ");
            String monthYear = departDateParts[1] + " " + departDateParts[2];
            String day = departDateParts[0];
            selectDate(monthYear, day);
            Classic.checkEquals(departDate, driver.findElement(By.id("ctl00_mainContent_view_date1")).getDomProperty("value"),
                    "the depart date field holds " + departDate);

            // Click on the search button with JavaScript, as the laptop did
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].click();", driver.findElement(By.name("ctl00$mainContent$btn_FindFlights")));

            WebElement availableFlights = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("availabilityTable0")));
            if (availableFlights.isDisplayed()) {
                System.out.println("Status -- Passed | Available Flights are displayed successfully");
            } else {
                System.out.println("Status -- Failed | Available Flights are not displayed");
            }
            System.out.println(availableFlights.findElement(By.tagName("caption")).getText());
            Classic.check(availableFlights.isDisplayed(), "the table of available flights is displayed");
            Classic.check(availableFlights.findElement(By.tagName("caption")).getText().contains("DEL to GOI"),
                    "the results are for DEL to GOI");
            Classic.check(availableFlights.findElements(By.cssSelector("tbody tr")).size() > 0, "at least one flight is listed");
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
                    for (WebElement dayCell : days) {
                        if (dayCell.getText().equals(day)) {
                            dayCell.click();
                            return;
                        }
                    }
                }
            }
            WebElement firstTitle = titles.get(0);
            driver.findElement(By.xpath("//a[@title='Next']")).click();
            // The picker draws its months again after "Next"
            wait.until(ExpectedConditions.stalenessOf(firstTitle));
        }
        throw new IllegalStateException(monthYear + " not found within 12 months");
    }
}
