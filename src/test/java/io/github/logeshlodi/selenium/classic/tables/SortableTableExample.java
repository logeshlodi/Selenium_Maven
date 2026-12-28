package io.github.logeshlodi.selenium.classic.tables;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Sort a table by clicking its column headers, and check the order: text columns A to Z and back,
 * a money column by its number, not its text. Topic 11 (tables). Compare {@link WebTableExample}
 * (reading the same table) and {@link PaginatedTableExample} (a table in pages).
 *
 * <p>What it teaches: read the column into a list, sort a copy in Java, and compare the two;
 * "$100.00" sorts before "$50.00" as text, so parse money before comparing. The second table
 * names its cells with classes ({@code td.last-name}), which makes a column easy to read.
 *
 * <p>Dec 2026 (control coverage): new program; the classic programs read this table but never
 * sorted it. It uses {@code the-internet.herokuapp.com/tables} ({@code -Dclassic.live=true}), whose
 * tables sort when a header is clicked, or its local copy {@code site/classic/theinternet/tables.html}
 * (the default), which got the same sorting.
 */
public class SortableTableExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/theinternet/tables.html", "https://the-internet.herokuapp.com/tables"));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            List<String> original = column(driver, "last-name");
            System.out.println("Last names as the page shows them: " + original);

            // First click: A to Z
            driver.findElement(By.cssSelector("#table2 thead .last-name")).click();
            List<String> ascending = original.stream().sorted().toList();
            wait.until(d -> column(d, "last-name").equals(ascending));
            Classic.checkEquals(ascending, column(driver, "last-name"), "one click sorts the last names A to Z");

            // Second click: Z to A
            driver.findElement(By.cssSelector("#table2 thead .last-name")).click();
            List<String> descending = original.stream().sorted(Comparator.reverseOrder()).toList();
            wait.until(d -> column(d, "last-name").equals(descending));
            Classic.checkEquals(descending, column(driver, "last-name"), "a second click sorts them Z to A");

            // A money column: compare the numbers, not the text
            driver.findElement(By.cssSelector("#table2 thead .dues")).click();
            wait.until(d -> isSorted(money(column(d, "dues"))));
            List<Double> dues = money(column(driver, "dues"));
            System.out.println("Dues after sorting: " + dues);
            Classic.check(isSorted(dues), "the dues are in number order, smallest first");
        } finally {
            driver.quit();
        }
    }

    private static List<String> column(WebDriver driver, String cellClass) {
        return driver.findElements(By.cssSelector("#table2 tbody td." + cellClass)).stream().map(WebElement::getText).toList();
    }

    private static List<Double> money(List<String> texts) {
        return texts.stream().map(text -> Double.parseDouble(text.replace("$", "").replace(",", ""))).toList();
    }

    private static boolean isSorted(List<Double> values) {
        return values.equals(values.stream().sorted().toList());
    }
}
