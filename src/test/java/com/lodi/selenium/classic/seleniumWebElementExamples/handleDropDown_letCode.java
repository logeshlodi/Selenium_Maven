package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;

/**
 * Drop-downs on LetCode with {@code Select} (single and multi-select), then a "Bootstrap"-style
 * drop-down on Semantic UI's site, which is made of {@code div}s, not a {@code <select>}: there
 * you click it open and click the item. Topic 12 (forms). Compare {@link handleDropDown_TestLeaf}.
 * The commented driver path and {@code findElementById} (removed in Selenium 4) are gone.
 */
public class handleDropDown_letCode {

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver();
        try {
            driver.get("https://letcode.in/dropdowns");
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));

            Select myFruits = new Select(driver.findElement(By.cssSelector("#fruits")));
            myFruits.selectByVisibleText("Apple");
            myFruits.selectByVisibleText("Banana");
            System.out.println(myFruits.isMultiple());
            myFruits.getOptions().forEach(option -> System.out.println(option.getText()));

            Select myCountry = new Select(driver.findElement(By.id("country")));
            myCountry.selectByValue("India");
            System.out.println(myCountry.getFirstSelectedOption().getText());

            Select myHeros = new Select(driver.findElement(By.id("superheros")));
            System.out.println("Is Multiple? " + myHeros.isMultiple());
            myHeros.selectByIndex(1);
            myHeros.selectByValue("bt");
            List<WebElement> allHeros = myHeros.getAllSelectedOptions();
            for (WebElement hero : allHeros) {
                System.out.println(hero.getText());
            }
            myHeros.deselectByIndex(1);

            // A drop-down without <select>
            driver.get("https://semantic-ui.com/modules/dropdown.html");
            driver.findElement(By.xpath("(//div[contains(@class,'ui selection')])[1]")).click();
            driver.findElement(By.xpath("(//div[text()='Male'])[1]")).click();
        } finally {
            driver.quit();
        }
    }
}
