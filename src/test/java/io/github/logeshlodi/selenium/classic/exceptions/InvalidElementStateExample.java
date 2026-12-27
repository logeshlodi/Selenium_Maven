package io.github.logeshlodi.selenium.classic.exceptions;

import org.openqa.selenium.By;
import org.openqa.selenium.InvalidElementStateException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Exception: {@code InvalidElementStateException}, thrown when an element is in a state that
 * does not allow the command, here {@code clear()} on a read-only field. Topic 3 (element state:
 * check {@code isEnabled()} or the {@code readonly} attribute first).
 *
 * <p>Uses {@code src/test/resources/site/classic/HiddenField.html} instead of a file in the
 * laptop's Documents folder. The program checks that the exception is thrown.
 */
public class InvalidElementStateExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        boolean thrown = false;
        try {
            driver.get(Classic.localUrl("classic/HiddenField.html"));
            WebElement textBox = driver.findElement(By.id("textID"));
            System.out.println("readonly: " + textBox.getDomProperty("readOnly"));
            textBox.clear();
        } catch (InvalidElementStateException e) {
            System.out.println("Thrown: " + e.getClass().getSimpleName());
            thrown = true;
        } finally {
            driver.quit();
        }
        Classic.check(thrown, "clear() on a read-only field throws InvalidElementStateException");
    }
}
