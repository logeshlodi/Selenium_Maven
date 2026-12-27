package io.github.logeshlodi.selenium.classic.interview;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Interview question: add up the prices in a web table and compare the sum with the table's
 * total row. Topic 11 (tables).
 *
 * <p>Runs on a local copy of LetCode's table page by default ({@code site/classic/letcode}),
 * {@code -Dclassic.live=true} on letcode.in/table. "Pass"/"Fail" is now a check that stops the
 * program when the sum is wrong. {@code lesson11_tables/TablesTest} does the same with a column found
 * by its header name.
 *
 * <p>Dec 2026: letcode.in now puts the total cells in a row ({@code tfoot/tr/td}), so the XPath
 * {@code tfoot/td[2]} found nothing; {@code tfoot//td[2]} matches both layouts.
 */
public class ItemsPriceTotalExample {

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
            driver.get(Classic.page("classic/letcode/table.html", "https://letcode.in/table"));
            WebElement table = driver.findElement(By.id("shopping"));
            List<WebElement> rows = table.findElements(By.cssSelector("tbody tr"));
            int sum = 0;
            for (WebElement row : rows) {
                List<WebElement> cols = row.findElements(By.tagName("td"));
                String text = cols.get(1).getText();
                System.out.println("within loop " + text);
                sum += Integer.parseInt(text.strip());
            }
            System.out.println("Total " + sum);
            // The total row lives in <tfoot>. LetCode now wraps it in a <tr> (tfoot/tr/td), so
            // "//" between tfoot and td works with or without that row.
            WebElement sumPrice = driver.findElement(By.xpath("//table[@id='shopping']/tfoot//td[2]"));
            int total = Integer.parseInt(sumPrice.getText().strip());
            System.out.println(total == sum ? "Pass" : "Fail");
            Classic.checkEquals(total, sum, "the sum of the prices equals the total row");
        } finally {
            driver.quit();
        }
    }
}
