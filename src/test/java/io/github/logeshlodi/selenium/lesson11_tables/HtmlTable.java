package io.github.logeshlodi.selenium.lesson11_tables;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * A small reusable helper for HTML tables: rows as maps from column name to cell text.
 *
 * <p>Finding cells by column <em>name</em> rather than position ({@code td[3]}) keeps tests
 * working when a column is added or moved. The table is read once per call, so call
 * {@link #rows()} again after the page changes it.
 */
public final class HtmlTable {

    private final WebElement table;

    public HtmlTable(WebElement table) {
        this.table = table;
    }

    public List<String> headers() {
        return table.findElements(By.cssSelector("thead th")).stream().map(WebElement::getText).toList();
    }

    public List<Map<String, String>> rows() {
        List<String> headers = headers();
        List<Map<String, String>> rows = new ArrayList<>();
        for (WebElement row : table.findElements(By.cssSelector("tbody tr"))) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            Map<String, String> values = new java.util.LinkedHashMap<>();
            for (int i = 0; i < headers.size() && i < cells.size(); i++) {
                values.put(headers.get(i), cells.get(i).getText());
            }
            rows.add(values);
        }
        return rows;
    }

    /** The {@code <tr>} element of the first row that matches, to click something inside it. */
    public WebElement rowElement(Predicate<Map<String, String>> match) {
        List<Map<String, String>> rows = rows();
        List<WebElement> elements = table.findElements(By.cssSelector("tbody tr"));
        for (int i = 0; i < rows.size(); i++) {
            if (match.test(rows.get(i))) {
                return elements.get(i);
            }
        }
        throw new IllegalArgumentException("No row matches");
    }
}
