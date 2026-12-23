package com.lodi.selenium.classic.framesHandlingExamples;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Frames on LeafGround: switch to a frame by index, step out with {@code parentFrame()}, chain
 * into a nested frame ({@code frame(1).switchTo().frame("frame2")}), come back with
 * {@code defaultContent()}, and count the frames. Topic 6 (frames). Compare
 * {@link handlingIFrames_LetCode}.
 */
public class handlingIFrames_TestLeaf {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.manage().window().maximize();
            driver.get("http://www.leafground.com/pages/frame.html");

            // A single frame by index (when it has no id or name); indexes start at zero
            driver.switchTo().frame(0);
            WebElement clickCheckboxinFirstFrame = driver.findElement(By.id("Click"));
            clickCheckboxinFirstFrame.click();
            System.out.println(clickCheckboxinFirstFrame.getText());

            // parentFrame() goes back one level, not all the way
            driver.switchTo().parentFrame();

            // Nested frames
            driver.switchTo().frame(1).switchTo().frame("frame2");
            WebElement clickCheckboxinNestedFrame = driver.findElement(By.id("Click1"));
            clickCheckboxinNestedFrame.click();
            System.out.println(clickCheckboxinNestedFrame.getText());

            // defaultContent() goes back to the page, however deep we are
            driver.switchTo().defaultContent();

            List<WebElement> totalFrames = driver.findElements(By.tagName("iframe"));
            System.out.println("No of Frames : " + totalFrames.size());
        } finally {
            driver.quit();
        }
    }
}
