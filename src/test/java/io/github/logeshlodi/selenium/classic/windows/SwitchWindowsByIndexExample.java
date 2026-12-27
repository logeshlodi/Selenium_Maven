package io.github.logeshlodi.selenium.classic.windows;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Switch between two windows by index: copy {@code getWindowHandles()} into a {@code List},
 * switch to the second, back to the first, close it, and switch to the one that is left.
 * Topic 7 (windows). Compare {@link CloseChildWindowsExample} (an Iterator).
 *
 * <p>Added a wait for the second window, because the click returns before the window exists.
 * Note that a {@code Set} of handles has no guaranteed order; Selenium returns them in the order
 * the windows opened, which is what this relies on. Each switch is checked by the window's
 * address. Runs on a local copy of LetCode's windows page by default; {@code -Dclassic.live=true}
 * opens letcode.in.
 *
 * <p>Dec 2026: LetCode moved the page from {@code /windows} to {@code /window} (the old address
 * opens a page without the button), so the live address is updated. Its full-page advert adds
 * {@code #google_vignette} to the address, so the addresses are compared without the {@code #} part.
 */
public class SwitchWindowsByIndexExample {

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/letcode/windows.html", "https://letcode.in/window"));
            String firstUrl = withoutFragment(driver.getCurrentUrl());
            System.out.println("first Window: " + driver.getWindowHandle());

            driver.findElement(By.id("home")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.numberOfWindowsToBe(2));
            Set<String> windowHandles = driver.getWindowHandles();
            System.out.println(windowHandles);

            List<String> windowList = new ArrayList<>(windowHandles);
            driver.switchTo().window(windowList.get(1));
            String secondUrl = withoutFragment(driver.getCurrentUrl());
            System.out.println(secondUrl);
            Classic.check(!secondUrl.equals(firstUrl), "the second window shows another page: " + secondUrl);

            driver.switchTo().window(windowList.get(0));
            System.out.println(driver.getCurrentUrl());
            Classic.checkEquals(firstUrl, withoutFragment(driver.getCurrentUrl()), "back in the first window");
            driver.close();

            windowList.clear();
            windowList.addAll(driver.getWindowHandles());
            driver.switchTo().window(windowList.get(0));
            System.out.println(driver.getCurrentUrl());
            Classic.checkEquals(secondUrl, withoutFragment(driver.getCurrentUrl()), "the window that is left is the second one");
        } finally {
            driver.quit();
        }
    }

    /**
     * The address without its {@code #...} part: letcode.in's full-page advert adds
     * {@code #google_vignette} to the address while it shows, which is still the same page.
     */
    static String withoutFragment(String url) {
        int hashIndex = url.indexOf('#');
        return hashIndex < 0 ? url : url.substring(0, hashIndex);
    }
}
