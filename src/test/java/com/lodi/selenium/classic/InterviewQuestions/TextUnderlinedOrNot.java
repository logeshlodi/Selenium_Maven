package com.lodi.selenium.classic.InterviewQuestions;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

import com.lodi.selenium.classic.Classic;

/**
 * Interview question: is a link underlined, before and after the mouse hovers over it? Reads
 * the CSS value {@code text-decoration}. Topics 3 (element state, CSS values) and 5 (actions).
 *
 * <p>Uses the Tamil language link, as on the laptop: on a local copy of Google India's home page
 * by default (the link is underlined only on hover, and the program checks both states), on
 * google.co.in with {@code -Dclassic.live=true}.
 */
public class TextUnderlinedOrNot {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.get(Classic.page("classic/google/index.html", "https://www.google.co.in"));
            WebElement tamil = driver.findElement(By.xpath("//a[contains(text(),'தமிழ்')]"));
            String before = tamil.getCssValue("text-decoration");
            System.out.println("Before hovering: " + before);
            new Actions(driver).moveToElement(tamil).perform();
            String after = tamil.getCssValue("text-decoration");
            System.out.println("After hovering: " + after);
            Classic.check(!before.contains("underline"), "the link is not underlined before hovering");
            Classic.check(after.contains("underline"), "the link is underlined while the mouse is over it");
        } finally {
            driver.quit();
        }
    }
}
