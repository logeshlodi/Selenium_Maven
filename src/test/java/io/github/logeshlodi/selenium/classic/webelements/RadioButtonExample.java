package io.github.logeshlodi.selenium.classic.webelements;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Radio buttons: click one, read which of a group is selected ({@code isSelected}), and click by
 * name. Topic 12 (forms). The laptop used long XPaths
 * ({@code //*[@id='contentblock']/section/div[2]/div/div/label[2]/input}) that broke when the page
 * changed; the roadmap explains why short locators (id, name, label text) last longer, and this
 * program now uses those.
 *
 * <p>Checks which buttons are selected after each step.
 *
 * <p>Dec 2026: LeafGround's old radio page ({@code pages/radio.html}) is gone. The program now uses
 * the two radio buttons of Selenium's own practice form,
 * {@code www.selenium.dev/selenium/web/web-form.html} ({@code -Dclassic.live=true}), or its local
 * copy {@code site/classic/seleniumdev/web-form.html} (the default).
 */
public class RadioButtonExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/seleniumdev/web-form.html", "https://www.selenium.dev/selenium/web/web-form.html"));

            // Which of the two is selected when the page opens?
            WebElement button1 = driver.findElement(By.id("my-radio-1"));
            WebElement button2 = driver.findElement(By.id("my-radio-2"));
            System.out.println("First Radio Button is Selected : " + button1.isSelected());
            System.out.println("Second Radio Button is Selected : " + button2.isSelected());
            Classic.check(button1.isSelected() != button2.isSelected(), "exactly one of the two is selected by default");

            // Click by id: the other one in the group is no longer selected
            button2.click();
            Classic.check(button2.isSelected() && !button1.isSelected(), "'Default radio' is selected after the click, and only it");

            // Click by name: findElement returns the first button of the group
            WebElement first = driver.findElement(By.name("my-radio"));
            first.click();
            Classic.check(first.isSelected() && !button2.isSelected(), "the first button of the group is selected after the click");
        } finally {
            driver.quit();
        }
    }
}
