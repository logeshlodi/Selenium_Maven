package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;

import com.lodi.selenium.classic.Classic;

/**
 * Drop-downs with {@code Select}: by value, by visible text, list the options, choose
 * by typing ({@code sendKeys}), and a multi-select with select, deselect and
 * {@code getAllSelectedOptions}. Topic 12 (forms). Compare {@link handleDropDown_letCode} and
 * {@code t12_forms/FormsTest}.
 *
 * <p>Each choice is checked with {@code getFirstSelectedOption()} or
 * {@code getAllSelectedOptions()}. Runs on a local copy of the page by default ({@code site/classic/leafground}); {@code -Dclassic.live=true}
 * opens LeafGround, whose pages have changed since.
 */
public class handleDropDown_TestLeaf {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/leafground/Dropdown.html", "http://www.leafground.com/pages/Dropdown.html"));

            // By value (the laptop comment said "by index"; selectByIndex(1) would pick the second option)
            Select dependants = new Select(driver.findElement(By.xpath("//select[@title='Number of dependants']")));
            dependants.selectByValue("0");
            Classic.checkEquals("0", dependants.getFirstSelectedOption().getText(), "selectByValue(\"0\")");

            // By visible text
            Select dropDown2 = new Select(driver.findElement(By.name("dropdown2")));
            dropDown2.selectByVisibleText("Appium");
            Classic.checkEquals("Appium", dropDown2.getFirstSelectedOption().getText(), "selectByVisibleText(\"Appium\")");

            // By value
            Select dropDown3 = new Select(driver.findElement(By.id("dropdown3")));
            dropDown3.selectByValue("4");
            Classic.checkEquals("Loadrunner", dropDown3.getFirstSelectedOption().getText(), "selectByValue(\"4\")");

            // Count and print the options
            Select dropDown = new Select(driver.findElement(By.className("dropdown")));
            List<WebElement> allOptions = dropDown.getOptions();
            System.out.println("No of Dropdown List : " + allOptions.size());
            for (WebElement option : allOptions) {
                System.out.println("Available Options are :  " + option.getText());
            }
            Classic.check(allOptions.size() > 1, "the drop-down has options (" + allOptions.size() + ")");

            // Choose by typing
            WebElement typed = driver.findElement(By.xpath("//*[contains(text(),'sendKeys')]/parent::select"));
            typed.sendKeys("UFT");
            Classic.checkEquals("UFT", new Select(typed).getFirstSelectedOption().getText(), "sendKeys(\"UFT\") chose UFT");

            // Multi-select
            Select select = new Select(driver.findElement(By.xpath("//*[contains(text(),'Select your programs')]/parent::select")));
            for (WebElement option : select.getOptions()) {
                System.out.println("Multi-Select DropDownList Options are : " + option.getText());
            }
            // isMultiple(): only a multi-select allows the steps below
            Classic.check(select.isMultiple(), "the last drop-down is a multi-select");
            if (select.isMultiple()) {
                select.selectByIndex(1);               // Selenium
                select.selectByValue("2");             // Appium
                select.selectByVisibleText("Loadrunner");
                System.out.println("Wrapped element : " + select.getWrappedElement().getTagName());
                System.out.println("First Selected Option is : " + select.getFirstSelectedOption().getText());
                System.out.println("The selected values in the dropdown options are:");
                select.getAllSelectedOptions().forEach(option -> System.out.println(option.getText()));
                Classic.checkEquals(List.of("Selenium", "Appium", "Loadrunner"), texts(select), "three programs selected");

                select.deselectByIndex(2);               // Appium
                select.deselectByVisibleText("Selenium");
                System.out.println("The selected values after deselect are:");
                select.getAllSelectedOptions().forEach(option -> System.out.println(option.getText()));
                Classic.checkEquals(List.of("Loadrunner"), texts(select), "after deselecting Appium and Selenium");

                select.deselectAll();
                Classic.check(select.getAllSelectedOptions().isEmpty(), "deselectAll() left nothing selected");
            }
        } finally {
            driver.quit();
        }
    }

    private static List<String> texts(Select select) {
        return select.getAllSelectedOptions().stream().map(WebElement::getText).toList();
    }
}
