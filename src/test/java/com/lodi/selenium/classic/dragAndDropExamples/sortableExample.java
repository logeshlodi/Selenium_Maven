package com.lodi.selenium.classic.dragAndDropExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

/**
 * Reorder a sortable list: hold item 2, move it over item 1, release. Topic 5 (actions).
 * Added the {@code release()}, without which the item stays "in the hand".
 */
public class sortableExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("https://jqueryui.com/sortable/");

            driver.switchTo().frame(0);

            List<WebElement> sortableList = driver.findElements(By.xpath("//ul[@id='sortable']/li"));
            System.out.println("No of Sortable : " + sortableList.size());

            new Actions(driver).clickAndHold(sortableList.get(1))
                    .moveToElement(sortableList.get(0))
                    .release()
                    .perform();

            driver.findElements(By.xpath("//ul[@id='sortable']/li"))
                    .forEach(item -> System.out.println(item.getText()));
        } finally {
            driver.quit();
        }
    }
}
