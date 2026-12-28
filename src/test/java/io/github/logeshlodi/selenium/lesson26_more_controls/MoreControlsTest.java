package io.github.logeshlodi.selenium.lesson26_more_controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.interactions.WheelInput;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.support.BrowserTest;
import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 26: more controls. Each test drives one control of {@code more-controls.html} the way a
 * user would, and checks what the page did. The classic programs show the same controls on public
 * practice sites ({@code classic.webelements.SliderExample}, {@code ReactSelectExample},
 * {@code classic.tables.PaginatedTableExample}...; see docs/classic-examples.md).
 */
@BrowserTest
@DisplayName("Topic 26: more controls")
class MoreControlsTest {

    private WebDriver driver;
    private PracticeSite site;
    private WebDriverWait wait;

    @BeforeEach
    void open(WebDriver driver, PracticeSite site) {
        this.driver = driver;
        this.site = site;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        driver.get(site.url("more-controls.html"));
    }

    @Test
    @DisplayName("a custom drop-down: open it and click an option, or use the arrow keys and Enter")
    void customDropDown() {
        // Not a <select>, so the Select class cannot drive it: click it open, then click the option
        WebElement button = driver.findElement(By.id("city-button"));
        button.click();
        assertThat(button.getDomAttribute("aria-expanded")).isEqualTo("true");
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[@role='option'][.='Mumbai']"))).click();
        assertThat(driver.findElement(By.id("city-result")).getText()).isEqualTo("Mumbai");
        assertThat(driver.findElement(By.id("city-list")).isDisplayed()).isFalse();

        // The keyboard way: two presses of the down arrow pick the second option
        button.sendKeys(Keys.ARROW_DOWN, Keys.ARROW_DOWN, Keys.ENTER);
        assertThat(driver.findElement(By.id("city-result")).getText()).isEqualTo("Bengaluru");
    }

    @Test
    @DisplayName("a slider: arrow keys, a drag, or JavaScript that fires the input event")
    void slider() {
        WebElement slider = driver.findElement(By.id("volume"));
        By result = By.id("volume-result");

        slider.sendKeys(Keys.ARROW_RIGHT, Keys.ARROW_RIGHT, Keys.ARROW_RIGHT);
        assertThat(driver.findElement(result).getText()).isEqualTo("3");

        // Press on the middle of the slider (5) and drag to its right end (10)
        new Actions(driver).clickAndHold(slider).moveByOffset(slider.getRect().getWidth() / 2, 0).release().perform();
        assertThat(slider.getDomProperty("value")).isEqualTo("10");

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = 7; arguments[0].dispatchEvent(new Event('input', {bubbles: true}));", slider);
        assertThat(driver.findElement(result).getText()).isEqualTo("7");
    }

    @Test
    @DisplayName("a date picker: open the calendar, go to next month, click a day")
    void datePicker() {
        LocalDate wanted = LocalDate.now().plusMonths(1).withDayOfMonth(15);
        String title = wanted.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + wanted.getYear();

        driver.findElement(By.id("travel-date")).click();
        driver.findElement(By.id("next-month")).click();
        assertThat(driver.findElement(By.id("month-title")).getText()).isEqualTo(title);
        driver.findElement(By.cssSelector("#days button[data-day='15']")).click();

        assertThat(driver.findElement(By.id("travel-date")).getDomProperty("value"))
                .isEqualTo(wanted.format(DateTimeFormatter.ISO_LOCAL_DATE));
        assertThat(driver.findElement(By.id("calendar")).isDisplayed()).isFalse();
    }

    @Test
    @DisplayName("a tooltip shows while the mouse is over its button, and hides after")
    void tooltip() {
        WebElement help = driver.findElement(By.id("help"));
        new Actions(driver).moveToElement(help).perform();
        WebElement tip = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[role='tooltip']")));
        assertThat(tip.getText()).isEqualTo("Passenger Name Record: your booking reference");
        // The tooltip is tied to the button for screen readers: aria-describedby names it
        assertThat(help.getDomAttribute("aria-describedby")).isEqualTo(tip.getDomAttribute("id"));

        new Actions(driver).moveToElement(driver.findElement(By.tagName("h1"))).perform();
        assertThat(wait.until(ExpectedConditions.invisibilityOf(tip))).isTrue();
    }

    @Test
    @DisplayName("a modal dialog: work inside it, close it with a button or Escape")
    void modalDialog() {
        driver.findElement(By.id("open-terms")).click();
        WebElement dialog = driver.findElement(By.id("terms"));
        assertThat(dialog.isDisplayed()).isTrue();
        assertThat(dialog.getDomProperty("open")).isEqualTo("true");

        // Escape closes a modal <dialog>
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        wait.until(ExpectedConditions.invisibilityOf(dialog));
        assertThat(driver.findElement(By.id("terms-result")).getText()).isEqualTo("not read");

        driver.findElement(By.id("open-terms")).click();
        driver.findElement(By.id("accept-terms")).click();
        wait.until(ExpectedConditions.invisibilityOf(dialog));
        assertThat(driver.findElement(By.id("terms-result")).getText()).isEqualTo("accepted");
    }

    @Test
    @DisplayName("a message that appears and goes away by itself: wait for both")
    void disappearingMessage() {
        driver.findElement(By.id("save")).click();
        By toast = By.id("toast");
        assertThat(wait.until(ExpectedConditions.visibilityOfElementLocated(toast)).getText()).isEqualTo("Saved");
        assertThat(wait.until(ExpectedConditions.invisibilityOfElementLocated(toast))).isTrue();
    }

    @Test
    @DisplayName("an infinite list: scroll to its end and wait for more items, until there are no more")
    void infiniteList() {
        WebElement feed = driver.findElement(By.id("feed"));
        By items = By.cssSelector("#feed li");
        assertThat(driver.findElements(items)).hasSize(10);

        // Scroll the list itself (not the window) with the wheel, from its own middle. The wheel
        // starts where the list is, so bring the list to the middle of the window first: Firefox's
        // scrollToElement only scrolls until the list's top edge shows, which can leave its middle
        // below the window and make the wheel's start point "out of bounds".
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", feed);
        new Actions(driver).scrollFromOrigin(WheelInput.ScrollOrigin.fromElement(feed), 0, 2000).perform();
        wait.until(ExpectedConditions.numberOfElementsToBe(items, 20));

        // Or with JavaScript: set the list's scrollTop to its full height, until it stops growing
        for (int expected = 30; expected <= 50; expected += 10) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollTop = arguments[0].scrollHeight;", feed);
            wait.until(ExpectedConditions.numberOfElementsToBe(items, expected));
        }
        assertThat(driver.findElements(items).getLast().getText()).isEqualTo("Item 50");
    }

    @Test
    @DisplayName("a table in pages: read every page with Next, then sort by amount")
    void tableInPages() {
        List<String> orders = new ArrayList<>();
        WebElement next = driver.findElement(By.id("next-page"));
        while (true) {
            driver.findElements(By.cssSelector("#orders tbody td:first-child")).forEach(cell -> orders.add(cell.getText()));
            if (!next.isEnabled()) {
                break;
            }
            String page = driver.findElement(By.id("page-info")).getText();
            next.click();
            wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(By.id("page-info"), page)));
        }
        assertThat(driver.findElement(By.id("page-info")).getText()).isEqualTo("Page 5 of 5");
        assertThat(orders).hasSize(23).doesNotHaveDuplicates().first().isEqualTo("ORD-1001");

        driver.findElement(By.id("sort-amount")).click();
        List<Integer> amounts = driver.findElements(By.cssSelector("#orders tbody td:nth-child(2)")).stream()
                .map(cell -> Integer.parseInt(cell.getText())).toList();
        assertThat(amounts).hasSize(5).isSorted();
        assertThat(driver.findElement(By.id("page-info")).getText()).isEqualTo("Page 1 of 5");
    }

    @Test
    @DisplayName("a whole form inside a frame: switch in, fill, submit, read the answer, switch back")
    void formInFrame() {
        driver.switchTo().frame(driver.findElement(By.id("address-frame")));
        driver.findElement(By.id("street")).sendKeys("12 Practice Street");
        driver.findElement(By.id("pin")).sendKeys("600001");
        driver.findElement(By.id("save-address")).click();
        assertThat(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("address-result"))).getText())
                .isEqualTo("Saved: 12 Practice Street, 600001");

        driver.switchTo().defaultContent();
        assertThat(driver.findElement(By.tagName("h1")).getText()).isEqualTo("More controls");
    }

    @Test
    @DisplayName("broken images (naturalWidth is 0) and broken links (the address answers 404)")
    void brokenImagesAndLinks() throws Exception {
        List<String> broken = new ArrayList<>();
        for (WebElement image : driver.findElements(By.cssSelector("#pictures img"))) {
            Boolean drawn = (Boolean) ((JavascriptExecutor) driver)
                    .executeScript("return arguments[0].complete && arguments[0].naturalWidth > 0;", image);
            if (!Boolean.TRUE.equals(drawn)) {
                broken.add(image.getDomAttribute("src"));
            }
        }
        assertThat(broken).containsExactly("api/missing-banner.png");

        // Selenium cannot see status codes: ask each link's address with Java's HttpClient
        Map<String, Integer> status = new HashMap<>();
        try (HttpClient http = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build()) {
            for (WebElement link : driver.findElements(By.cssSelector("#links a"))) {
                String href = link.getDomProperty("href");
                int code = http.send(HttpRequest.newBuilder(URI.create(href)).build(), HttpResponse.BodyHandlers.discarding()).statusCode();
                status.put(link.getText(), code);
            }
        }
        assertThat(status).containsEntry("Tables", 200).containsEntry("Login", 200).containsEntry("An old page", 404);
    }

    @Test
    @DisplayName("local storage is shared by the site's tabs, session storage belongs to one tab")
    void webStorage() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("localStorage.setItem('theme', 'dark'); sessionStorage.setItem('step', '2');");
        driver.navigate().refresh();
        assertThat(js.executeScript("return localStorage.getItem('theme');")).isEqualTo("dark");
        assertThat(js.executeScript("return sessionStorage.getItem('step');")).isEqualTo("2");

        String first = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB);
        driver.get(site.url("more-controls.html"));
        assertThat(js.executeScript("return localStorage.getItem('theme');")).isEqualTo("dark");
        assertThat(js.executeScript("return sessionStorage.getItem('step');")).isNull();
        driver.close();
        driver.switchTo().window(first);

        js.executeScript("localStorage.clear(); sessionStorage.clear();");
        assertThat(js.executeScript("return localStorage.length + sessionStorage.length;")).isEqualTo(0L);
    }
}
