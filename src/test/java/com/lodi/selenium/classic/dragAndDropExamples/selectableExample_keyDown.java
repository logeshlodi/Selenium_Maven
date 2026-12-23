package com.lodi.selenium.classic.dragAndDropExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

/**
 * Select several items with Control held down: {@code keyDown(Keys.CONTROL)}, clicks,
 * {@code keyUp}. Topic 5 (actions). Added {@code keyUp}, so the key is not left pressed for the
 * next action. On a Mac, use {@code Keys.COMMAND}.
 */
public class selectableExample_keyDown {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("https://jqueryui.com/selectable/");

            driver.switchTo().frame(0);

            List<WebElement> selectableList = driver.findElements(By.xpath("//ol[@id='selectable']/li"));
            System.out.println("No of Selectable : " + selectableList.size());

            new Actions(driver).keyDown(Keys.CONTROL)
                    .click(selectableList.get(0))
                    .click(selectableList.get(1))
                    .click(selectableList.get(2))
                    .click(selectableList.get(6))
                    .keyUp(Keys.CONTROL)
                    .perform();

            System.out.println("Selected: " + driver.findElements(By.cssSelector("#selectable .ui-selected")).size());
        } finally {
            driver.quit();
        }
    }
}
