package io.github.logeshlodi.selenium.classic.webelements;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Drop-downs with {@code Select}: by value, by visible text, by index, list the options, choose
 * by typing ({@code sendKeys}), and a multi-select with select, deselect and
 * {@code getAllSelectedOptions}. Topic 12 (forms). Compare {@link CustomDropDownExample} and
 * {@code lesson12_forms/FormsTest}.
 *
 * <p>Each choice is checked with {@code getFirstSelectedOption()} or
 * {@code getAllSelectedOptions()}.
 *
 * <p>Dec 2026: LeafGround's old drop-down page ({@code pages/Dropdown.html}) is gone, and its new
 * one uses drop-downs drawn by its framework, which {@code Select} cannot drive. The program now
 * uses two pages Selenium keeps for its own tests: the single drop-down of
 * {@code www.selenium.dev/selenium/web/web-form.html} and the multi-select of
 * {@code .../formPage.html} ({@code -Dclassic.live=true}), or their local copies in
 * {@code site/classic/seleniumdev} (the default). The class keeps its old name so the topic list
 * still finds it.
 */
public class SelectDropDownExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/seleniumdev/web-form.html", "https://www.selenium.dev/selenium/web/web-form.html"));
            Select dropDown = new Select(driver.findElement(By.name("my-select")));

            // By value
            dropDown.selectByValue("2");
            Classic.checkEquals("Two", dropDown.getFirstSelectedOption().getText(), "selectByValue(\"2\")");

            // By visible text
            dropDown.selectByVisibleText("Three");
            Classic.checkEquals("Three", dropDown.getFirstSelectedOption().getText(), "selectByVisibleText(\"Three\")");

            // By index: indexes start at zero, so 1 is the second option
            dropDown.selectByIndex(1);
            Classic.checkEquals("One", dropDown.getFirstSelectedOption().getText(), "selectByIndex(1)");

            // Count and print the options
            List<WebElement> allOptions = dropDown.getOptions();
            System.out.println("No of Dropdown List : " + allOptions.size());
            for (WebElement option : allOptions) {
                System.out.println("Available Options are :  " + option.getText());
            }
            Classic.checkEquals(4, allOptions.size(), "the drop-down has a prompt and three options");

            // Choose by typing, as a user would with the keyboard
            WebElement typedDropDown = driver.findElement(By.name("my-select"));
            typedDropDown.sendKeys("Two");
            Classic.checkEquals("Two", new Select(typedDropDown).getFirstSelectedOption().getText(), "sendKeys(\"Two\") chose Two");

            // Multi-select, on the second page
            driver.get(Classic.page("classic/seleniumdev/formPage.html", "https://www.selenium.dev/selenium/web/formPage.html"));
            Select select = new Select(driver.findElement(By.id("multi")));
            for (WebElement option : select.getOptions()) {
                System.out.println("Multi-Select DropDownList Options are : " + option.getText());
            }
            // isMultiple(): only a multi-select allows the steps below
            Classic.check(select.isMultiple(), "#multi is a multi-select");
            if (select.isMultiple()) {
                Classic.checkEquals(List.of("Eggs", "Sausages"), texts(select), "selected when the page opens");
                select.deselectAll();
                select.selectByIndex(1);                   // Ham
                select.selectByValue("sausages");
                select.selectByVisibleText("Onion gravy");
                System.out.println("Wrapped element : " + select.getWrappedElement().getTagName());
                System.out.println("First Selected Option is : " + select.getFirstSelectedOption().getText());
                System.out.println("The selected values in the dropdown options are:");
                select.getAllSelectedOptions().forEach(option -> System.out.println(option.getText()));
                Classic.checkEquals(List.of("Ham", "Sausages", "Onion gravy"), texts(select), "three options selected");

                select.deselectByIndex(2);                 // Sausages
                select.deselectByVisibleText("Ham");
                System.out.println("The selected values after deselect are:");
                select.getAllSelectedOptions().forEach(option -> System.out.println(option.getText()));
                Classic.checkEquals(List.of("Onion gravy"), texts(select), "after deselecting Sausages and Ham");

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
