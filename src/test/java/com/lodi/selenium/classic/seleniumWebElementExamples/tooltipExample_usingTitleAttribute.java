package com.lodi.selenium.classic.seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Tooltip, way 1: read the text from an attribute, without hovering. The browser's own tooltip
 * (and jQuery UI's) shows the {@code title} attribute. Topic 3 (attributes). Way 2 is
 * {@link tooltipExample_usingActionClass}. {@code getAttribute} became {@code getDomAttribute}.
 *
 * <p>Checks that the attributes hold the tooltip texts.
 *
 * <p>Dec 2026: the seleniumpractise blog page with the Bootstrap tooltip ("Hover over me",
 * {@code data-original-title}) no longer has it. The program now reads the {@code title}
 * attributes on jQuery UI's tooltip demo,
 * {@code jqueryui.com/resources/demos/tooltip/default.html} ({@code -Dclassic.live=true}): the
 * "Your age" field, which the laptop already named as the example, and the "Tooltips" link. The
 * default is a local copy ({@code site/classic/jqueryui/tooltip-default.html}). On a page with
 * Bootstrap 5 the same idea reads {@code data-bs-title} (older Bootstrap: {@code data-original-title}).
 */
public class tooltipExample_usingTitleAttribute {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.get(Classic.page("classic/jqueryui/tooltip-default.html",
                    "https://jqueryui.com/resources/demos/tooltip/default.html"));

            String tooltip = driver.findElement(By.id("age")).getDomAttribute("title");
            System.out.println("Tooltip Present is : " + tooltip);
            Classic.checkEquals("We ask for your age only for statistical purposes.", tooltip, "the field's tooltip text is in title");

            String linkTooltip = driver.findElement(By.linkText("Tooltips")).getDomAttribute("title");
            System.out.println("Link tooltip is : " + linkTooltip);
            Classic.checkEquals("That's what this widget is", linkTooltip, "the link's tooltip text is in title");
        } finally {
            driver.quit();
        }
    }
}
