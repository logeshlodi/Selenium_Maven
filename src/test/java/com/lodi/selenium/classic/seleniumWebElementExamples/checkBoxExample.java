package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Check boxes: tick some, read whether one is ticked ({@code isSelected}), untick the ticked
 * ones, and tick all in a group. Topic 12 (forms) and topic 3 ({@code isSelected}).
 */
public class checkBoxExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("http://www.leafground.com/pages/checkbox.html");

            driver.findElement(By.xpath("//*[text()='Java']/input")).click();
            driver.findElement(By.xpath("//*[text()='SQL']/input")).click();

            // Is the check box ticked?
            WebElement selenium = driver.findElement(By.xpath("//*[text()='Selenium']/input"));
            System.out.println("Checkbox is Selected or not : " + selenium.isSelected());

            // Untick the ticked ones
            for (String label : List.of("Not Selected", "I am Selected")) {
                WebElement checkbox = driver.findElement(By.xpath("//*[text()='" + label + "']/input"));
                if (checkbox.isSelected()) {
                    checkbox.click();
                }
            }

            // Tick all
            List<WebElement> checkAll = driver.findElements(By.xpath("//*[contains(text(),'Option')]/input"));
            for (WebElement checkAllCheckBox : checkAll) {
                checkAllCheckBox.click();
            }
        } finally {
            driver.quit();
        }
    }
}
