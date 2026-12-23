package com.lodi.selenium.classic.InterviewQuestions;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Interview question: add up the prices in a web table and compare the sum with the table's
 * total row. Topic 11 (tables).
 *
 * <p>Runs on LetCode's table page. {@code t11_tables/TablesTest} does the same with a column
 * found by its header name and an assertion instead of printing "Pass".
 */
public class ItemsPrice {

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver();
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
            driver.get("https://letcode.in/table");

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
            WebElement sumPrice = driver.findElement(By.xpath("//table[@id='shopping']/tfoot/td[2]"));
            System.out.println(Integer.parseInt(sumPrice.getText().strip()) == sum ? "Pass" : "Fail");
        } finally {
            driver.quit();
        }
    }
}
