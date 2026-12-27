package io.github.logeshlodi.selenium.classic.tables;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Read a web table: headers, rows and cells; act in the row with a given text; and find the row
 * with the highest and the lowest value in a column. Topic 11 (tables).
 *
 * <p>Changed: no {@code E:\} driver path. {@code lesson11_tables/TablesTest} finds the column by its
 * header name and wraps the table in a small {@code HtmlTable} class, so a new column does not
 * break the index numbers used here.
 *
 * <p>Dec 2026: LeafGround's old table page ({@code pages/table.html}, a task list with progress
 * values and check boxes) is gone. The program now reads the first table of
 * {@code the-internet.herokuapp.com/tables} ({@code -Dclassic.live=true}), or its local copy
 * ({@code site/classic/theinternet/tables.html}, the default): people with the amount each is due.
 * The steps are the laptop's: find a row by its text and use the link in that row (instead of
 * ticking its box), and find the row with an extreme value with {@code Collections.min/max} and an
 * XPath built from the value. Two people are due the lowest amount, so the program shows how to
 * find every row with that value, not only the first.
 */
public class WebTableExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/theinternet/tables.html", "https://the-internet.herokuapp.com/tables"));
            WebElement table = driver.findElement(By.id("table1"));

            // Header details
            List<WebElement> tableHeader = table.findElements(By.tagName("th"));
            System.out.println("No of Table Headers : " + tableHeader.size());
            for (WebElement headerElement : tableHeader) {
                System.out.println("Header Value : " + headerElement.getText());
            }

            // Rows
            List<WebElement> allRows = table.findElements(By.cssSelector("tbody tr"));
            int rowSize = allRows.size();
            System.out.println("No of Table Rows : " + rowSize);
            for (WebElement rowElement : allRows) {
                System.out.println("Row Values are : " + rowElement.getText());
            }

            // Cells
            List<WebElement> allCells = table.findElements(By.tagName("td"));
            System.out.println("No of Table Cells : " + allCells.size());
            for (WebElement cellElement : allCells) {
                System.out.println("Column Value is : " + cellElement.getText());
            }
            Classic.check(tableHeader.size() == 6 && rowSize == 4 && allCells.size() == 24, "the table has 6 headers, 4 rows and 24 cells");

            // Click "edit" in the row of this person (the name could come from an Excel sheet)
            String personToEdit = "Bach";
            WebElement editLink = null;
            for (int i = 1; i <= rowSize; i++) {
                String lastName = driver.findElement(By.xpath("//table[@id='table1']/tbody/tr[" + i + "]/td[1]")).getText();
                System.out.println(lastName);
                if (lastName.equalsIgnoreCase(personToEdit)) {
                    editLink = driver.findElement(By.xpath("//table[@id='table1']/tbody/tr[" + i + "]/td[6]/a[text()='edit']"));
                    editLink.click();
                    break;
                }
            }
            Classic.check(editLink != null && driver.getCurrentUrl().endsWith("#edit"), "'edit' in the row of " + personToEdit + " was clicked");

            // The amount each person is due, as numbers
            List<Double> dueAmounts = new ArrayList<>();
            for (WebElement row : allRows) {
                List<WebElement> rowCells = row.findElements(By.tagName("td"));
                String dueText = rowCells.get(3).getText().replace("$", "");
                dueAmounts.add(Double.parseDouble(dueText.strip()));
            }
            System.out.println(dueAmounts);

            // The row with the highest amount: build the XPath from the value
            String highestDue = String.format(Locale.ENGLISH, "$%.2f", Collections.max(dueAmounts));
            // \" puts a double quote inside the XPath string
            String finalXpath = "//table[@id='table1']//td[normalize-space()=\"" + highestDue + "\"]/preceding-sibling::td[last()]";
            System.out.println(finalXpath);
            String highest = driver.findElement(By.xpath(finalXpath)).getText();
            System.out.println("Highest due: " + highestDue + " by " + highest);
            Classic.checkEquals("Doe", highest, "the person with the highest amount due (" + highestDue + ")");

            // The lowest amount: two rows have it, so findElements returns both
            String lowestDue = String.format(Locale.ENGLISH, "$%.2f", Collections.min(dueAmounts));
            List<String> lowest = driver.findElements(By.xpath(
                    "//table[@id='table1']//td[normalize-space()=\"" + lowestDue + "\"]/preceding-sibling::td[last()]"))
                    .stream().map(WebElement::getText).toList();
            System.out.println("Lowest due: " + lowestDue + " by " + lowest);
            Classic.checkEquals(List.of("Smith", "Conway"), lowest, "the people with the lowest amount due (" + lowestDue + ")");
        } finally {
            driver.quit();
        }
    }
}
