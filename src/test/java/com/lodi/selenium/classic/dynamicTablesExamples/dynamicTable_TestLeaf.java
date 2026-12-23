package com.lodi.selenium.classic.dynamicTablesExamples;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Read a web table: headers, rows and cells; tick the checkbox in the row with a given text; and
 * tick the row with the lowest progress value. Topic 11 (tables).
 *
 * <p>Changed: no {@code E:\} driver path. {@code t11_tables/TablesTest} finds the column by its
 * header name and wraps the table in a small {@code HtmlTable} class, so a new column does not
 * break the index numbers used here. Checks that both rows were ticked.
 *
 * <p>Runs on a local copy of LeafGround's table page by default ({@code site/classic/leafground});
 * {@code -Dclassic.live=true} opens the laptop's address on LeafGround, which has redesigned its site since.
 */
public class dynamicTable_TestLeaf {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/leafground/table.html", "http://www.leafground.com/pages/table.html"));
            WebElement findTable = driver.findElement(By.id("table_id"));

            // Header details
            List<WebElement> tableHeader = findTable.findElements(By.tagName("th"));
            System.out.println("No of Table Headers : " + tableHeader.size());
            for (WebElement headerElement : tableHeader) {
                System.out.println("Header Value : " + headerElement.getText());
            }

            // Rows
            List<WebElement> allrows = driver.findElements(By.cssSelector("tbody tr"));
            int rowSize = allrows.size();
            System.out.println("No of Table Rows : " + rowSize);
            for (WebElement rowElement : allrows) {
                System.out.println("Row Values are : " + rowElement.getText());
            }

            // Cells
            List<WebElement> allcolumns = driver.findElements(By.tagName("td"));
            System.out.println("No of Table Cells : " + allcolumns.size());
            for (WebElement columnElement : allcolumns) {
                System.out.println("Column Value is : " + columnElement.getText());
            }
            Classic.check(!tableHeader.isEmpty() && rowSize > 1 && !allcolumns.isEmpty(), "the table has headers, rows and cells");

            // Tick the "Vital Task" checkbox of the row with this text (could come from an Excel sheet)
            String scolumnValue = "Learn to interact with Elements";
            WebElement ticked = null;
            for (int i = 2; i <= rowSize; i++) {
                String sValue = driver.findElement(By.xpath("//table/tbody/tr[" + i + "]/td[1]")).getText();
                System.out.println(sValue);
                if (sValue.equalsIgnoreCase(scolumnValue)) {
                    ticked = driver.findElement(By.xpath("//tbody/tr[" + i + "]/td[3]/input[1]"));
                    ticked.click();
                    break;
                }
            }
            Classic.check(ticked != null && ticked.isSelected(), "the row '" + scolumnValue + "' is ticked");

            // Tick the "Vital Task" checkbox of the row with the lowest progress
            List<Integer> storeProgressInList = new ArrayList<>();
            for (int i = 1; i < rowSize; i++) {
                List<WebElement> rowsList = allrows.get(i).findElements(By.tagName("td"));
                String progress = rowsList.get(1).getText().replace("%", "");
                storeProgressInList.add(Integer.parseInt(progress.strip()));
            }
            System.out.println(storeProgressInList);
            String findMin = Collections.min(storeProgressInList) + "%";
            System.out.println("Lowest progress: " + findMin);
            // \" puts a double quote inside the XPath string
            String finalXpath = "//*[normalize-space()=\"" + findMin + "\"]/following::td[1]/input";
            System.out.println(finalXpath);
            WebElement lowest = driver.findElement(By.xpath(finalXpath));
            lowest.click();
            Classic.check(lowest.isSelected(), "the row with the lowest progress (" + findMin + ") is ticked");
        } finally {
            driver.quit();
        }
    }
}
