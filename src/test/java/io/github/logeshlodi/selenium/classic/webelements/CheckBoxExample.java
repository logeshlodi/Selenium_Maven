package io.github.logeshlodi.selenium.classic.webelements;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Check boxes: tick one, read whether one is ticked ({@code isSelected}), untick the ticked
 * ones, and tick all in a group. Topic 12 (forms) and topic 3 ({@code isSelected}).
 *
 * <p>Checks every step with {@code isSelected()}.
 *
 * <p>Dec 2026: LeafGround's old check box page ({@code pages/checkbox.html}) is gone, and its new
 * one draws its own boxes over hidden inputs. The program now uses the plain check boxes of
 * Selenium's own practice form, {@code www.selenium.dev/selenium/web/web-form.html}
 * ({@code -Dclassic.live=true}): one ticked, one not, both named {@code my-check}. The default is a
 * local copy ({@code site/classic/seleniumdev/web-form.html}).
 */
public class CheckBoxExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/seleniumdev/web-form.html", "https://www.selenium.dev/selenium/web/web-form.html"));

            // Is the check box ticked when the page opens?
            WebElement checked = driver.findElement(By.id("my-check-1"));
            System.out.println("Checkbox is Selected or not : " + checked.isSelected());
            Classic.check(checked.isSelected(), "'Checked checkbox' is ticked when the page opens");

            // Tick one
            WebElement unchecked = driver.findElement(By.id("my-check-2"));
            Classic.check(!unchecked.isSelected(), "'Default checkbox' is not ticked when the page opens");
            unchecked.click();
            Classic.check(unchecked.isSelected(), "'Default checkbox' is ticked after the click");

            // Untick the ticked ones
            List<WebElement> group = driver.findElements(By.name("my-check"));
            for (WebElement checkbox : group) {
                if (checkbox.isSelected()) {
                    checkbox.click();
                }
            }
            Classic.check(group.stream().noneMatch(WebElement::isSelected), "no box in the group is ticked");

            // Tick all
            for (WebElement checkAllCheckBox : group) {
                checkAllCheckBox.click();
            }
            Classic.check(group.size() == 2 && group.stream().allMatch(WebElement::isSelected),
                    "all " + group.size() + " boxes in the group are ticked");
        } finally {
            driver.quit();
        }
    }
}
