package io.github.logeshlodi.selenium.lesson11_tables;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 11: web tables. Read cells, find a row by its content, act on a button in that row,
 * and check the order after sorting.
 */
@BrowserTest
@DisplayName("Topic 11: tables")
class TablesTest {

    private WebDriver driver;
    private HtmlTable table;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        driver.get(site.url("tables.html"));
        this.table = new HtmlTable(driver.findElement(By.id("employees")));
    }

    @Test
    @DisplayName("read one cell with XPath, the classic interview answer")
    void cellWithXpath() {
        // Row whose first cell is Ravi, then its third cell. Works, but depends on positions.
        String city = driver.findElement(By.xpath("//table[@id='employees']//tr[td[1]='Ravi']/td[3]")).getText();
        assertThat(city).isEqualTo("Bengaluru");
    }

    @Test
    @DisplayName("read every row by column name")
    void rowsByColumnName() {
        assertThat(table.headers()).containsExactly("Name", "Team", "City", "Salary", "Action");

        List<Map<String, String>> rows = table.rows();
        assertThat(rows).hasSize(4);
        assertThat(rows).filteredOn(row -> row.get("Team").equals("QA")).extracting(row -> row.get("Name"))
                .containsExactly("Asha", "Meena");
        int total = rows.stream().mapToInt(row -> Integer.parseInt(row.get("Salary"))).sum();
        assertThat(total).isEqualTo(277000);
    }

    @Test
    @DisplayName("click the button in the row of one person")
    void actionInRow() {
        WebElement row = table.rowElement(rowValues -> rowValues.get("Name").equals("Meena"));
        row.findElement(By.cssSelector("button.edit")).click();

        assertThat(driver.findElement(By.id("edit-result")).getText()).isEqualTo("Editing Meena");
    }

    @Test
    @DisplayName("check the order after sorting")
    void sorting() {
        driver.findElement(By.id("sort-salary")).click();

        List<Integer> salaries = table.rows().stream().map(rowValues -> Integer.parseInt(rowValues.get("Salary"))).toList();
        assertThat(salaries).isSorted();
    }
}
