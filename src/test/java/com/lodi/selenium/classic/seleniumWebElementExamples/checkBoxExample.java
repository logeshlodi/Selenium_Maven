package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Check boxes: tick some, read whether one is ticked ({@code isSelected}), untick the ticked
 * ones, and tick all in a group. Topic 12 (forms) and topic 3 ({@code isSelected}).
 *
 * <p>Checks every step with {@code isSelected()}. Runs on a local copy of the page by default ({@code site/classic/leafground}); {@code -Dclassic.live=true}
 * opens LeafGround, whose pages have changed since.
 */
public class checkBoxExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/leafground/checkbox.html", "http://www.leafground.com/pages/checkbox.html"));

            driver.findElement(By.xpath("//*[text()='Java']/input")).click();
            driver.findElement(By.xpath("//*[text()='SQL']/input")).click();
            Classic.check(driver.findElement(By.xpath("//*[text()='Java']/input")).isSelected()
                    && driver.findElement(By.xpath("//*[text()='SQL']/input")).isSelected(), "Java and SQL are ticked");

            // Is the check box ticked?
            WebElement selenium = driver.findElement(By.xpath("//*[text()='Selenium']/input"));
            System.out.println("Checkbox is Selected or not : " + selenium.isSelected());
            Classic.check(selenium.isSelected(), "Selenium is ticked when the page opens");

            // Untick the ticked ones
            for (String label : List.of("Not Selected", "I am Selected")) {
                WebElement checkbox = driver.findElement(By.xpath("//*[text()='" + label + "']/input"));
                if (checkbox.isSelected()) {
                    checkbox.click();
                }
                Classic.check(!checkbox.isSelected(), "'" + label + "' is not ticked");
            }

            // Tick all
            List<WebElement> checkAll = driver.findElements(By.xpath("//*[contains(text(),'Option')]/input"));
            for (WebElement checkAllCheckBox : checkAll) {
                checkAllCheckBox.click();
            }
            Classic.check(!checkAll.isEmpty() && checkAll.stream().allMatch(WebElement::isSelected),
                    "all " + checkAll.size() + " options are ticked");
        } finally {
            driver.quit();
        }
    }
}
