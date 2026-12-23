package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;

/**
 * Drop-downs with {@code Select}: by value, by visible text, list the options, choose
 * by typing ({@code sendKeys}), and a multi-select with select, deselect and
 * {@code getAllSelectedOptions}. Topic 12 (forms). Compare {@link handleDropDown_letCode} and
 * {@code t12_forms/FormsTest}.
 */
public class handleDropDown_TestLeaf {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get("http://www.leafground.com/pages/Dropdown.html");

            // By value (the laptop comment said "by index"; selectByIndex(1) would pick the second option)
            Select dependants = new Select(driver.findElement(By.xpath("//select[@title='Number of dependants']")));
            dependants.selectByValue("0");

            // By visible text
            Select dropDown2 = new Select(driver.findElement(By.name("dropdown2")));
            dropDown2.selectByVisibleText("Appium");

            // By value
            Select dropDown3 = new Select(driver.findElement(By.id("dropdown3")));
            dropDown3.selectByValue("4");

            // Count and print the options
            Select dropDown = new Select(driver.findElement(By.className("dropdown")));
            List<WebElement> allOptions = dropDown.getOptions();
            System.out.println("No of Dropdown List : " + allOptions.size());
            for (WebElement option : allOptions) {
                System.out.println("Available Options are :  " + option.getText());
            }

            // Choose by typing
            driver.findElement(By.xpath("//*[contains(text(),'sendKeys')]/parent::select")).sendKeys("UFT");

            // Multi-select
            Select select = new Select(driver.findElement(By.xpath("//*[contains(text(),'Select your programs')]/parent::select")));
            for (WebElement option : select.getOptions()) {
                System.out.println("Multi-Select DropDownList Options are : " + option.getText());
            }

            // isMultiple(): only a multi-select allows the steps below
            if (select.isMultiple()) {
                select.selectByIndex(1);               // Selenium
                select.selectByValue("2");             // Appium
                select.selectByVisibleText("Loadrunner");

                System.out.println("Wrapped element : " + select.getWrappedElement().getTagName());
                System.out.println("First Selected Option is : " + select.getFirstSelectedOption().getText());

                System.out.println("The selected values in the dropdown options are:");
                select.getAllSelectedOptions().forEach(option -> System.out.println(option.getText()));

                select.deselectByIndex(2);               // Appium
                select.deselectByVisibleText("Selenium");

                System.out.println("The selected values after deselect are:");
                select.getAllSelectedOptions().forEach(option -> System.out.println(option.getText()));

                select.deselectAll();
            }
        } finally {
            driver.quit();
        }
    }
}
