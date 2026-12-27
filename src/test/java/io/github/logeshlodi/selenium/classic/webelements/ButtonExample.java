package io.github.logeshlodi.selenium.classic.webelements;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * What Selenium can read from a button: click it, its position ({@code getLocation}), its colour
 * ({@code getCssValue("background-color")}), its size ({@code getSize}) and whether it is enabled.
 * Topic 3 (element state). Selenium 4 also has {@code getRect()}, which gives position and size
 * together.
 *
 * <p>Checks that the click opened another page, that the colour is a CSS colour, and that
 * {@code getRect()} agrees with {@code getLocation()} and {@code getSize()}.
 *
 * <p>Dec 2026: LeafGround's old {@code pages/Button.html} is gone. The new
 * {@code www.leafground.com/button.xhtml} ({@code -Dclassic.live=true}) has the same tasks, each
 * button after an {@code <h5>} heading; its ids are made up by the page framework, so each button
 * is found from its heading. The default is a local copy ({@code site/classic/leafground/button.html}).
 * The old checks against fixed values (light green, 150 by 40) belonged to the old page.
 */
public class ButtonExample {

    /** The first button after the {@code <h5>} heading that starts with the given words. */
    static By buttonAfter(String heading) {
        return By.xpath("//h5[starts-with(normalize-space(),'" + heading + "')]/following::button[1]");
    }

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            String buttonPage = Classic.page("classic/leafground/button.html", "https://www.leafground.com/button.xhtml");
            driver.get(buttonPage);

            // Click a button: it opens the dashboard, so the title changes
            String titleBefore = driver.getTitle();
            driver.findElement(buttonAfter("Click and Confirm title")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(webDriver -> !titleBefore.equals(webDriver.getTitle()));
            System.out.println("Title after the click : " + driver.getTitle());
            Classic.check(!driver.getTitle().equals(titleBefore), "the button opened another page (" + driver.getTitle() + ")");
            driver.navigate().back();

            // Enabled or not
            WebElement disabled = driver.findElement(buttonAfter("Confirm if the button is disabled"));
            System.out.println("Button is enabled : " + disabled.isEnabled());
            Classic.check(!disabled.isEnabled(), "the 'Disabled' button is disabled");

            // Position
            Point position = driver.findElement(buttonAfter("Find the position of the Submit button")).getLocation();
            System.out.printf("X Value is : %d  Y Value is : %d%n", position.getX(), position.getY());
            Classic.check(position.getX() >= 0 && position.getY() >= 0, "the button has a place on the page");

            // Colour: the browser always answers in rgb() or rgba()
            String color = driver.findElement(buttonAfter("Find the Save button color")).getCssValue("background-color");
            System.out.println("Color of the Button : " + color);
            Classic.check(color.matches("rgba?\\(.*\\)"), "the button's background colour is a CSS colour: " + color);

            // Size
            WebElement buttonSize = driver.findElement(buttonAfter("Find the height and width of this button"));
            Dimension size = buttonSize.getSize();
            System.out.printf("Height is : %d  Width is : %d%n", size.getHeight(), size.getWidth());
            Classic.check(size.getWidth() > 0 && size.getHeight() > 0, "the button has a size: " + size);
            System.out.println("getRect(): " + buttonSize.getRect().getDimension() + " at " + buttonSize.getRect().getPoint());
            Classic.check(buttonSize.getRect().getDimension().equals(size)
                    && buttonSize.getRect().getPoint().equals(buttonSize.getLocation()), "getRect() = getLocation() + getSize()");
        } finally {
            driver.quit();
        }
    }
}
