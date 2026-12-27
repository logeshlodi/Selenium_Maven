package io.github.logeshlodi.selenium.classic.tables;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Read a table's headers, count its rows, and tick the checkbox in the row whose last name is
 * "Chatterjee". Topic 11 (tables), on LetCode's table page. Compare
 * {@link WebTableExample} and {@code lesson11_tables/TablesTest}.
 *
 * <p>The laptop's "Pass"/"fail" print is now a check, and the tick is checked too. Runs on a local
 * copy of the page by default ({@code site/classic/letcode}); {@code -Dclassic.live=true} opens letcode.in.
 *
 * <p>Dec 2026: on letcode.in an advert in a frame caught the checkbox click
 * ({@code ElementClickInterceptedException}). The program now scrolls the checkbox to the middle
 * of the window and clicks again, and clicks with JavaScript if an advert is in the middle too; the
 * local copy has an advert bar at the bottom so both runs meet the same problem.
 */
public class TableRowCheckboxExample {

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/letcode/table.html", "https://letcode.in/table"));
            WebElement table = driver.findElement(By.id("simpletable"));
            for (WebElement header : table.findElements(By.tagName("th"))) {
                System.out.println(header.getText());
            }

            List<WebElement> allRows = table.findElements(By.cssSelector("tbody tr"));
            int rowCount = allRows.size();
            System.out.println("Rows size: " + rowCount);
            System.out.println(rowCount == 3 ? "Pass" : "fail");
            Classic.checkEquals(3, rowCount, "the table has three rows");

            WebElement present = null;
            for (WebElement row : allRows) {
                List<WebElement> cells = row.findElements(By.tagName("td"));
                String lastName = cells.get(1).getText();
                System.out.println(lastName);
                if (lastName.equals("Chatterjee")) {
                    present = cells.get(3).findElement(By.tagName("input"));
                    clickEvenUnderAnAdvert(driver, present);
                    break;
                }
            }
            Classic.check(present != null && present.isSelected(), "Chatterjee's checkbox is ticked");
        } finally {
            driver.quit();
        }
    }

    /**
     * Selenium scrolls an element just into view before it clicks, so it can end up at the very
     * bottom of the window, under LetCode's advert. The click then fails with
     * {@link ElementClickInterceptedException} ("Other element would receive the click"). Scroll
     * the element to the middle of the window and click again.
     */
    static void clickEvenUnderAnAdvert(ChromeDriver driver, WebElement element) {
        try {
            element.click();
        } catch (ElementClickInterceptedException covered) {
            System.out.println("Something covers the checkbox, scrolling it to the middle: "
                    + covered.getRawMessage().lines().findFirst().orElse(""));
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center', inline: 'center'});", element);
            try {
                element.click();
            } catch (ElementClickInterceptedException stillCovered) {
                // Adverts can also sit in the middle of the page. The last resort is a JavaScript
                // click: it reaches the element whatever lies over it, which a real user could not do,
                // so use it only for things that are not what the test is about.
                System.out.println("Still covered, clicking with JavaScript");
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
            }
        }
    }
}
