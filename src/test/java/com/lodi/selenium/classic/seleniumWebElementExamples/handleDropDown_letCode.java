package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;

import com.lodi.selenium.classic.Classic;

/**
 * Drop-downs on LetCode with {@code Select} (single and multi-select), then a "Bootstrap"-style
 * drop-down on Semantic UI's site, which is made of {@code div}s, not a {@code <select>}: there
 * you click it open and click the item. Topic 12 (forms). Compare {@link handleDropDown_TestLeaf}.
 * The commented driver path and {@code findElementById} (removed in Selenium 4) are gone.
 *
 * <p>Each choice is checked. Runs on local copies of both pages by default
 * ({@code site/classic/letcode}, {@code site/classic/semantic}); {@code -Dclassic.live=true}
 * opens letcode.in and semantic-ui.com.
 */
public class handleDropDown_letCode {

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/letcode/dropdowns.html", "https://letcode.in/dropdowns"));
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));

            Select myFruits = new Select(driver.findElement(By.cssSelector("#fruits")));
            myFruits.selectByVisibleText("Apple");
            myFruits.selectByVisibleText("Banana");
            System.out.println(myFruits.isMultiple());
            myFruits.getOptions().forEach(option -> System.out.println(option.getText()));
            Classic.check(!myFruits.isMultiple(), "the fruit list is a single select");
            Classic.checkEquals("Banana", myFruits.getFirstSelectedOption().getText(), "a single select keeps only the last choice");

            Select myCountry = new Select(driver.findElement(By.id("country")));
            myCountry.selectByValue("India");
            System.out.println(myCountry.getFirstSelectedOption().getText());
            Classic.checkEquals("India", myCountry.getFirstSelectedOption().getText(), "selectByValue(\"India\")");

            Select myHeros = new Select(driver.findElement(By.id("superheros")));
            System.out.println("Is Multiple? " + myHeros.isMultiple());
            myHeros.selectByIndex(1);
            myHeros.selectByValue("bt");
            List<WebElement> allHeros = myHeros.getAllSelectedOptions();
            for (WebElement hero : allHeros) {
                System.out.println(hero.getText());
            }
            Classic.checkEquals(2, allHeros.size(), "two heroes selected in the multi-select");
            myHeros.deselectByIndex(1);
            Classic.checkEquals(1, myHeros.getAllSelectedOptions().size(), "one hero left after deselectByIndex(1)");

            // A drop-down without <select>
            driver.get(Classic.page("classic/semantic/dropdown.html", "https://semantic-ui.com/modules/dropdown.html"));
            WebElement dropdown = driver.findElement(By.xpath("(//div[contains(@class,'ui selection')])[1]"));
            dropdown.click();
            driver.findElement(By.xpath("(//div[text()='Male'])[1]")).click();
            Classic.check(dropdown.getText().contains("Male"), "the div drop-down shows 'Male'");
        } finally {
            driver.quit();
        }
    }
}
