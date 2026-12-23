package com.lodi.selenium.classic.InterviewQuestions;

import java.time.Duration;

import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

/**
 * Interview question: type into a field without locating it yourself. Topics 2 (locators) and
 * 17 (PageFactory).
 *
 * <ul>
 *   <li>Method 1: {@code switchTo().activeElement()} returns the element that has the focus;
 *       Google puts the focus in the search box.</li>
 *   <li>Method 2: {@code PageFactory} fills a field named {@code q} by its name or id when the
 *       field has no {@code @FindBy}. On the laptop the field was {@code static}; here it is an
 *       instance field with {@code @FindBy(name = "q")}, which says what it finds.</li>
 * </ul>
 */
public class activeElementExamples {

    @FindBy(name = "q")
    WebElement q;

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("https://www.google.co.in");

            // Method 1
            driver.switchTo().activeElement().sendKeys("Theni" + Keys.ENTER);

            // Method 2
            driver.get("https://www.google.co.in");
            activeElementExamples page = PageFactory.initElements(driver, activeElementExamples.class);
            page.q.sendKeys("Theni" + Keys.ENTER);
        } finally {
            driver.quit();
        }
    }
}
