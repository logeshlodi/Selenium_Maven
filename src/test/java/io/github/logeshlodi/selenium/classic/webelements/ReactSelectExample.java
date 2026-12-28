package io.github.logeshlodi.selenium.classic.webelements;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * A React drop-down (react-select), single and multiple. Such a drop-down is not a
 * {@code <select>}, so {@code Select} cannot drive it: you type into its search box, wait for
 * the option you want and press Enter, the way a keyboard user does. Topic 12 (forms). Compare
 * {@link SelectDropDownExample} (a real {@code <select>}) and {@link CustomDropDownExample}
 * (a drop-down you click open).
 *
 * <p>Checks the value the single drop-down shows, the chips the multi-select shows, and that the
 * cross on a chip removes it. react-select's class names are made at build time
 * ({@code css-1dimb5e-singleValue}), so the program matches only their readable end
 * ({@code [class*='singleValue']}) and uses the input ids, which react-select numbers in page
 * order.
 *
 * <p>Dec 2026 (control coverage): new program, for a kind of drop-down no classic program had. It
 * uses {@code demoqa.com/select-menu} ({@code -Dclassic.live=true}) or its local copy
 * {@code site/classic/demoqa/select-menu.html} (the default). demoqa shows adverts, so the program
 * scrolls each drop-down to the middle of the window and clicks a chip's cross with JavaScript if
 * an advert lies over it.
 */
public class ReactSelectExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/demoqa/select-menu.html", "https://demoqa.com/select-menu"));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            JavascriptExecutor js = (JavascriptExecutor) driver;

            // Single choice: type part of the option, wait for it in the menu, press Enter
            WebElement single = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("react-select-2-input")));
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", single);
            single.sendKeys("A root");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[starts-with(@id,'react-select-2-option')][.='A root option']")));
            single.sendKeys(Keys.ENTER);
            String chosen = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("#withOptGroup [class*='singleValue']"))).getText();
            Classic.checkEquals("A root option", chosen, "the single drop-down shows the option chosen by typing");

            // Multiple choice: each Enter adds a chip
            WebElement multi = driver.findElement(By.id("react-select-4-input"));
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", multi);
            for (String colour : List.of("Blue", "Red")) {
                multi.sendKeys(colour);
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[starts-with(@id,'react-select-4-option')][.='" + colour + "']")));
                multi.sendKeys(Keys.ENTER);
            }
            Classic.checkEquals(List.of("Blue", "Red"), chips(driver), "the multi-select shows a chip for each choice");

            // Remove a chip with its cross: the last part of the chip whose label is Blue
            WebElement removeBlue = driver.findElement(
                    By.xpath("//div[contains(@class,'multiValue')][div[1][.='Blue']]/div[last()]"));
            try {
                removeBlue.click();
            } catch (org.openqa.selenium.ElementClickInterceptedException advert) {
                System.out.println("Something lies over the cross (an advert); clicking it with JavaScript");
                js.executeScript("arguments[0].click();", removeBlue);
            }
            wait.until(d -> chips(d).size() == 1);
            Classic.checkEquals(List.of("Red"), chips(driver), "the cross removed Blue");
        } finally {
            driver.quit();
        }
    }

    /** The chips of the multi-select, in order. */
    private static List<String> chips(WebDriver driver) {
        return driver.findElements(By.cssSelector("[class*='multiValue'] > div:first-child")).stream()
                .map(WebElement::getText).toList();
    }
}
