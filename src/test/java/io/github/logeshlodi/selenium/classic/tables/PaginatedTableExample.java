package io.github.logeshlodi.selenium.classic.tables;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * A table split into pages, the kind most admin screens have: read every row by walking the
 * pages with "Next", sort by a column, search, and change the page size. Topic 11 (tables).
 * Compare {@link WebTableExample} (one page) and {@link SortableTableExample}.
 *
 * <p>What it teaches: the rows on the screen are only one page, so a count of {@code tr} is not
 * the table's size; read the total from the page's own "Showing 1 to 10 of 57 entries" text and
 * check that the pages add up to it. After each click, wait for that text to change, because the
 * table redraws itself in place.
 *
 * <p>Checks the total, that no row was read twice, the order after sorting by age, that the
 * search leaves only matching rows, and the page size.
 *
 * <p>Dec 2026 (control coverage): new program, for paging, which no practice site in this
 * repository had. It uses the "zero configuration" example of DataTables, the table library's own
 * demo page ({@code datatables.net/examples/core/basic_init/zero_configuration.html}, with
 * {@code -Dclassic.live=true}), or its local copy {@code site/classic/datatables/zero_configuration.html}
 * (the default), which keeps DataTables' ids and classes.
 */
public class PaginatedTableExample {

    private static final Pattern INFO = Pattern.compile("Showing (\\d+) to (\\d+) of (\\d+) entries");

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/datatables/zero_configuration.html",
                    "https://datatables.net/examples/core/basic_init/zero_configuration.html"));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            By info = By.id("example_info");
            wait.until(ExpectedConditions.textMatches(info, INFO));
            int total = numbers(driver.findElement(info).getText())[2];
            System.out.println("The table says it has " + total + " rows");

            // Read every page: the names in the first column, then "Next" until it is disabled
            List<String> names = new ArrayList<>();
            while (true) {
                driver.findElements(By.cssSelector("#example tbody tr td:first-child"))
                        .forEach(cell -> names.add(cell.getText()));
                WebElement next = driver.findElement(By.cssSelector("button.dt-paging-button.next"));
                if (next.getDomAttribute("class").contains("disabled")) {
                    break;
                }
                String before = driver.findElement(info).getText();
                click(driver, next);
                wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(info, before)));
            }
            Classic.checkEquals(total, names.size(), "the pages add up to the total");
            Classic.checkEquals(total, new HashSet<>(names).size(), "no row was read twice");

            // Sort by age: click the column's header, wait until the page marks it sorted
            WebElement ageHeader = driver.findElement(By.xpath("//table[@id='example']//th[.//*[normalize-space()='Age']]"));
            click(driver, ageHeader);
            wait.until(d -> "ascending".equals(ageHeader.getDomAttribute("aria-sort")));
            List<Integer> ages = driver.findElements(By.cssSelector("#example tbody tr td:nth-child(4)")).stream()
                    .map(cell -> Integer.parseInt(cell.getText().strip())).toList();
            System.out.println("Ages on the first page after sorting: " + ages);
            Classic.check(ages.equals(ages.stream().sorted().toList()), "the first page is in age order");

            // Search: only rows with the word stay
            WebElement search = driver.findElement(By.cssSelector("input.dt-input[type='search']"));
            String before = driver.findElement(info).getText();
            search.sendKeys("Tokyo");
            wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(info, before)));
            List<String> offices = driver.findElements(By.cssSelector("#example tbody tr td:nth-child(3)")).stream()
                    .map(WebElement::getText).toList();
            System.out.println("Offices after searching for Tokyo: " + offices);
            Classic.check(!offices.isEmpty() && offices.stream().allMatch("Tokyo"::equals), "every row left is in Tokyo");

            // Page size: a real <select>, so Select drives it
            // Empty the search with keys (they fire the input event the table listens to), so all rows are back
            search.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            wait.until(ExpectedConditions.textToBe(info, "Showing 1 to 10 of " + total + " entries"));
            new Select(driver.findElement(By.cssSelector("select.dt-input"))).selectByValue("25");
            wait.until(ExpectedConditions.textMatches(info, Pattern.compile("Showing 1 to 25 of " + total + " entries")));
            Classic.checkEquals(25, driver.findElements(By.cssSelector("#example tbody tr")).size(), "25 rows per page");
        } finally {
            driver.quit();
        }
    }

    private static int[] numbers(String infoText) {
        Matcher matcher = INFO.matcher(infoText);
        Classic.check(matcher.find(), "the table's info text is '" + infoText + "'");
        return new int[] {Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(3))};
    }

    /** Scrolls to the element and clicks it; JavaScript only if something lies over it. */
    private static void click(WebDriver driver, WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        try {
            element.click();
        } catch (org.openqa.selenium.ElementClickInterceptedException covered) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }
}
