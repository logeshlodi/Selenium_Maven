package com.lodi.selenium.classic.framesHandlingExamples;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import com.lodi.selenium.classic.Classic;

/**
 * Frames on LeafGround: switch to a frame by index, step out with {@code parentFrame()}, chain
 * into a nested frame ({@code frame(2).switchTo().frame("frame2")}), come back with
 * {@code defaultContent()}, and count the frames. Topic 6 (frames). Compare
 * {@link handlingIFrames_LetCode}.
 *
 * <p>Checks that each button changed its text after the click, and the number of frames. Runs on
 * a local copy of the page by default ({@code site/classic/leafground}); {@code -Dclassic.live=true}
 * opens LeafGround.
 *
 * <p>Dec 2026: LeafGround's old {@code pages/frame.html} is gone. The new
 * {@code www.leafground.com/frame.xhtml} has the same three frames in another order (the nested
 * frame is now the third, index 2) and the nested button is also {@code id="Click"}; the program
 * and the local copy follow it.
 */
public class handlingIFrames_TestLeaf {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/leafground/frame.html", "https://www.leafground.com/frame.xhtml"));

            // A single frame by index (when it has no id or name); indexes start at zero
            driver.switchTo().frame(0);
            WebElement clickCheckboxinFirstFrame = driver.findElement(By.id("Click"));
            clickCheckboxinFirstFrame.click();
            System.out.println(clickCheckboxinFirstFrame.getText());
            Classic.check(clickCheckboxinFirstFrame.getText().contains("Clicked"), "the button in frame 0 was clicked");

            // parentFrame() goes back one level, not all the way
            driver.switchTo().parentFrame();

            // Nested frames: the third frame (index 2) holds a frame named "frame2"
            driver.switchTo().frame(2).switchTo().frame("frame2");
            WebElement clickCheckboxinNestedFrame = driver.findElement(By.id("Click"));
            clickCheckboxinNestedFrame.click();
            System.out.println(clickCheckboxinNestedFrame.getText());
            Classic.check(clickCheckboxinNestedFrame.getText().contains("Clicked"), "the button in the nested frame was clicked");

            // defaultContent() goes back to the page, however deep we are
            driver.switchTo().defaultContent();
            List<WebElement> totalFrames = driver.findElements(By.tagName("iframe"));
            System.out.println("No of Frames : " + totalFrames.size());
            Classic.check(Classic.live() ? !totalFrames.isEmpty() : totalFrames.size() == 3, "the page has " + totalFrames.size() + " frames");
        } finally {
            driver.quit();
        }
    }
}
