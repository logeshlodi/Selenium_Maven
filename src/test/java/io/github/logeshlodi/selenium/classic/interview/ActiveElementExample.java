package io.github.logeshlodi.selenium.classic.interview;

import java.time.Duration;

import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Interview question: type into a field without locating it yourself. Topics 2 (locators) and
 * 17 (PageFactory).
 *
 * <ul>
 *   <li>Method 1: {@code switchTo().activeElement()} returns the element that has the focus;
 *       Google puts the focus in the search box.</li>
 *   <li>Method 2: {@code PageFactory} fills a field named {@code q} by its name or id when the
 *       field has no {@code @FindBy}. On the laptop the field was {@code static}; here it is an
 *       instance field, {@code searchBox}, with {@code @FindBy(name = "q")}, which says what it finds.</li>
 * </ul>
 * Runs against a local copy of Google's search page by default and checks that each method
 * searched; {@code -Dclassic.live=true} opens Google itself.
 */
public class ActiveElementExample {

    @FindBy(name = "q")
    WebElement searchBox;

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            String start = Classic.page("classic/google/index.html", "https://www.google.co.in");
            driver.get(start);

            // Method 1
            driver.switchTo().activeElement().sendKeys("Theni" + Keys.ENTER);
            wait.until(ExpectedConditions.titleContains("Theni"));
            Classic.check(driver.getTitle().contains("Theni"), "method 1 (activeElement) searched for Theni");

            // Method 2
            driver.get(start);
            ActiveElementExample page = PageFactory.initElements(driver, ActiveElementExample.class);
            page.searchBox.sendKeys("Theni" + Keys.ENTER);
            wait.until(ExpectedConditions.titleContains("Theni"));
            Classic.check(driver.getTitle().contains("Theni"), "method 2 (PageFactory) searched for Theni");
        } finally {
            driver.quit();
        }
    }
}
