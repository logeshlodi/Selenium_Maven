package com.lodi.selenium.classic.dynamicTablesExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Read a table's headers, count its rows, and tick the checkbox in the row whose last name is
 * "Chatterjee". Topic 11 (tables), on LetCode's table page. Compare
 * {@link dynamicTable_TestLeaf} and {@code t11_tables/TablesTest}.
 */
public class dynamicTable_letCode {

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver();
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("https://letcode.in/table");
            WebElement table = driver.findElement(By.id("simpletable"));

            for (WebElement header : table.findElements(By.tagName("th"))) {
                System.out.println(header.getText());
            }

            List<WebElement> allrows = table.findElements(By.cssSelector("tbody tr"));
            int size = allrows.size();
            System.out.println("Rows size: " + size);
            System.out.println(size == 3 ? "Pass" : "fail");

            for (WebElement row : allrows) {
                List<WebElement> cells = row.findElements(By.tagName("td"));
                String lastName = cells.get(1).getText();
                System.out.println(lastName);
                if (lastName.equals("Chatterjee")) {
                    cells.get(3).findElement(By.tagName("input")).click();
                    break;
                }
            }
        } finally {
            driver.quit();
        }
    }
}
