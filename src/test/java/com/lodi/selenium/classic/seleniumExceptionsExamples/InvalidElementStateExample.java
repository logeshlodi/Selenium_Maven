package com.lodi.selenium.classic.seleniumExceptionsExamples;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Exception: {@code InvalidElementStateException}, thrown when an element is in a state that
 * does not allow the command, here {@code clear()} on a read-only field. Topic 3 (element state:
 * check {@code isEnabled()} or the {@code readonly} attribute first).
 *
 * <p>Uses {@code src/test/resources/classic/HiddenField.html} instead of a file in the laptop's
 * Documents folder. The program catches the exception and prints its name.
 */
public class InvalidElementStateExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get(Classic.localPage("HiddenField.html"));

            WebElement textBox = driver.findElement(By.id("textID"));
            System.out.println("readonly: " + textBox.getDomProperty("readOnly"));
            textBox.clear();
        } catch (WebDriverException e) {
            System.out.println("Thrown: " + e.getClass().getSimpleName());
        } finally {
            driver.quit();
        }
    }
}
