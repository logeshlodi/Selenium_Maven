package io.github.logeshlodi.selenium.lesson25_xpath_css;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 25: XPath and CSS in depth.
 *
 * <p>Rules of thumb: anchor on something stable (a label, a header, a test attribute), then walk to
 * the element; never count from the top of the page; prefer CSS when no text is involved, XPath when
 * you need text or to go up the tree.
 */
@BrowserTest
@DisplayName("Topic 25: XPath and CSS in depth")
class XPathAndCssTest {

    private WebDriver driver;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        driver.get(site.url("xpath.html"));
    }

    private String text(By by) {
        return driver.findElement(by).getText();
    }

    @Nested
    @DisplayName("XPath axes: walking from a stable anchor")
    class Axes {

        @Test
        @DisplayName("following-sibling: the amount in the row of a reference")
        void followingSibling() {
            assertThat(text(By.xpath("//td[text()='T-1003']/following-sibling::td[2]"))).isEqualTo("899.99");
        }

        @Test
        @DisplayName("preceding-sibling: the reference to the left of an amount")
        void precedingSibling() {
            assertThat(text(By.xpath("//td[text()='40.00']/preceding-sibling::td[last()]"))).isEqualTo("T-1002");
        }

        @Test
        @DisplayName("parent and ancestor: from a badge up to its row")
        void parentAndAncestor() {
            WebElement row = driver.findElement(By.xpath("//span[text()='Reversed']/ancestor::tr"));
            assertThat(row.getDomAttribute("data-status")).isEqualTo("reversed");
            assertThat(driver.findElement(By.xpath("//span[text()='Declined']/..")).getTagName()).isEqualTo("td");
        }

        @Test
        @DisplayName("a button in the row that has some text: up, then down")
        void upThenDown() {
            driver.findElement(By.xpath("//tr[td[text()='T-1003']]//button")).click();
            assertThat(text(By.id("message"))).isEqualTo("Refund started for T-1003");
        }

        @Test
        @DisplayName("descendant and following: inside a card, and after a heading")
        void descendantAndFollowing() {
            assertThat(text(By.xpath("//article[h2='Credit card']/descendant::b"))).isEqualTo("1881");
            assertThat(text(By.xpath("//h2[text()='Debit card']/following::b[1]"))).isEqualTo("4242");
        }

        @Test
        @DisplayName("a cell by its column header, whatever the column order")
        void cellByHeader() {
            // Count the headers before "Amount" to know its column, then read that cell in the row.
            String xpath = "//tr[td[1]='T-1001']/td[count(//th[text()='Amount']/preceding-sibling::th) + 1]";
            assertThat(text(By.xpath(xpath))).isEqualTo("12.50");
        }
    }

    @Nested
    @DisplayName("XPath functions and operators")
    class Functions {

        @Test
        @DisplayName("normalize-space: text with extra spaces")
        void normalizeSpace() {
            // text()='Pixel Electronics' fails: the cell holds "  Pixel   Electronics ".
            assertThat(driver.findElements(By.xpath("//td[text()='Pixel Electronics']"))).isEmpty();
            assertThat(driver.findElements(By.xpath("//td[normalize-space()='Pixel Electronics']"))).hasSize(1);
        }

        @Test
        @DisplayName("starts-with and contains: ids that change on every load")
        void dynamicIds() {
            WebElement search = driver.findElement(By.xpath("//input[starts-with(@id,'merchant-search-')]"));
            assertThat(search.getDomAttribute("placeholder")).isEqualTo("Search merchants");
            assertThat(driver.findElements(By.xpath("//input[contains(@class,'field')]"))).hasSize(2);
        }

        @Test
        @DisplayName("and, or, not: combining conditions")
        void combining() {
            assertThat(driver.findElements(By.xpath("//button[text()='Refund' and not(@disabled)]"))).hasSize(2);
            assertThat(driver.findElements(By.xpath("//tr[@data-status='declined' or @data-status='reversed']"))).hasSize(2);
        }

        @Test
        @DisplayName("position, last() and the brackets that change what an index means")
        void indexes() {
            // //tbody//button[last()] means the last button inside each parent; (//tbody//button)[last()] is the last one on the page.
            assertThat(text(By.xpath("(//tbody//button[text()='Refund'])[last()]/ancestor::tr/td[1]"))).isEqualTo("T-1004");
            assertThat(text(By.xpath("//tbody/tr[position()=2]/td[1]"))).isEqualTo("T-1002");
            assertThat(driver.findElements(By.xpath("//tbody/tr[position()>2]"))).hasSize(2);
        }

        @Test
        @DisplayName("a label that is only text next to a checkbox")
        void textNextToAnInput() {
            WebElement box = driver.findElement(By.xpath("//span[text()='Approved only']/preceding-sibling::input[1]"));
            assertThat(box.getDomAttribute("name")).isEqualTo("only-approved");
        }

        @Test
        @DisplayName("count() and numbers: rows with a negative amount")
        void numbers() {
            assertThat(driver.findElements(By.xpath("//td[@class='amount'][number(.) < 0]"))).hasSize(1);
            assertThat(driver.findElements(By.xpath("//td[@class='amount'][number(.) > 100]"))).hasSize(1);
        }
    }

    @Nested
    @DisplayName("CSS selectors that do the same")
    class Css {

        @Test
        @DisplayName("attribute operators: ^= starts, $= ends, *= contains")
        void attributeOperators() {
            assertThat(driver.findElement(By.cssSelector("input[id^='merchant-search-']")).getDomAttribute("type")).isEqualTo("search");
            assertThat(driver.findElements(By.cssSelector("span[class$='-ok']"))).hasSize(2);
            assertThat(driver.findElements(By.cssSelector("[class*='badge-']"))).hasSize(4);
        }

        @Test
        @DisplayName("several classes, children and siblings")
        void structure() {
            assertThat(driver.findElement(By.cssSelector("button.btn.btn-primary")).getText()).isEqualTo("Apply filters");
            assertThat(driver.findElements(By.cssSelector("#transactions > tbody > tr"))).hasSize(4);
            assertThat(driver.findElement(By.cssSelector("input[name='only-approved'] + span")).getText()).isEqualTo("Approved only");
        }

        @Test
        @DisplayName(":nth-child, :not and :disabled")
        void pseudoClasses() {
            assertThat(text(By.cssSelector("#transactions tbody tr:nth-child(3) td:nth-child(1)"))).isEqualTo("T-1003");
            assertThat(driver.findElements(By.cssSelector("tbody button:not(:disabled)"))).hasSize(2);
            assertThat(driver.findElements(By.cssSelector("tbody button:disabled"))).hasSize(2);
        }

        @Test
        @DisplayName(":has walks down to decide, like an XPath predicate")
        void has() {
            // CSS has no "up" step, but :has() selects a parent by what it contains (all current browsers).
            List<WebElement> approved = driver.findElements(By.cssSelector("tr:has(.badge-ok)"));
            assertThat(approved).extracting(row -> row.findElement(By.cssSelector("td")).getText())
                    .containsExactly("T-1001", "T-1003");
            // An article followed by a blocked card: :has() can look at siblings too.
            assertThat(driver.findElement(By.cssSelector("#cards article:has(+ .card-blocked)")).getDomAttribute("data-card"))
                    .isEqualTo("debit");
        }

        @Test
        @DisplayName("what CSS cannot do: match on text")
        void noTextMatching() {
            // There is no :contains() in CSS. For text, use XPath or filter in Java.
            WebElement grocer = driver.findElements(By.cssSelector("tbody td:nth-child(2)")).stream()
                    .filter(td -> td.getText().equals("Corner Grocer")).findFirst().orElseThrow();
            assertThat(grocer.findElement(By.xpath("./preceding-sibling::td[1]")).getText()).isEqualTo("T-1001");
        }
    }
}
