package io.github.logeshlodi.selenium.classic.webelements;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Drop-downs on LetCode with {@code Select} (single and multi-select), then a "Bootstrap"-style
 * drop-down on Semantic UI's site, which is made of {@code div}s, not a {@code <select>}: there
 * you click it open and click the item. Topic 12 (forms). Compare {@link SelectDropDownExample}.
 * The commented driver path and {@code findElementById} (removed in Selenium 4) are gone.
 *
 * <p>Each choice is checked. Runs on local copies of both pages by default
 * ({@code site/classic/letcode}, {@code site/classic/semantic}); {@code -Dclassic.live=true}
 * opens letcode.in and semantic-ui.com.
 */
public class CustomDropDownExample {

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/letcode/dropdowns.html", "https://letcode.in/dropdowns"));
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));

            Select fruitsDropDown = new Select(driver.findElement(By.cssSelector("#fruits")));
            fruitsDropDown.selectByVisibleText("Apple");
            fruitsDropDown.selectByVisibleText("Banana");
            System.out.println(fruitsDropDown.isMultiple());
            fruitsDropDown.getOptions().forEach(option -> System.out.println(option.getText()));
            Classic.check(!fruitsDropDown.isMultiple(), "the fruit list is a single select");
            Classic.checkEquals("Banana", fruitsDropDown.getFirstSelectedOption().getText(), "a single select keeps only the last choice");

            Select countryDropDown = new Select(driver.findElement(By.id("country")));
            countryDropDown.selectByValue("India");
            System.out.println(countryDropDown.getFirstSelectedOption().getText());
            Classic.checkEquals("India", countryDropDown.getFirstSelectedOption().getText(), "selectByValue(\"India\")");

            Select heroesDropDown = new Select(driver.findElement(By.id("superheros")));
            System.out.println("Is Multiple? " + heroesDropDown.isMultiple());
            heroesDropDown.selectByIndex(1);
            heroesDropDown.selectByValue("bt");
            List<WebElement> selectedHeroes = heroesDropDown.getAllSelectedOptions();
            for (WebElement hero : selectedHeroes) {
                System.out.println(hero.getText());
            }
            Classic.checkEquals(2, selectedHeroes.size(), "two heroes selected in the multi-select");
            heroesDropDown.deselectByIndex(1);
            Classic.checkEquals(1, heroesDropDown.getAllSelectedOptions().size(), "one hero left after deselectByIndex(1)");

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
