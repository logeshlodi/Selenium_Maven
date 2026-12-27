package io.github.logeshlodi.selenium.classic.windows;

import java.time.Duration;
import java.util.Iterator;
import java.util.Set;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Close every pop-up window except the main one: loop over {@code getWindowHandles()} with an
 * {@code Iterator}, switch to each handle that is not the parent, print its title and close it,
 * then switch back. Topic 7 (windows). The approach is from the Learn Automation tutorials.
 *
 * <p>Changed: no {@code D:\} driver path. Naukri used to open pop-ups on load and no longer does,
 * so the program runs on a local copy that opens two pop-ups when it loads
 * ({@code site/classic/naukri}), waits for them, and checks that only the parent window is left.
 * {@code -Dclassic.live=true} opens naukri.com, where the loop may find only the parent window.
 * {@code lesson07_windows/WindowsTest} opens its own windows on the local practice site.
 */
public class CloseChildWindowsExample {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver(Classic.chromeOptions());
        try {
            driver.manage().window().maximize();
            driver.get(Classic.page("classic/naukri/index.html", "https://www.naukri.com/"));
            if (!Classic.live()) {
                new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.numberOfWindowsToBe(3));
            }

            // The handle of the current (parent) window
            String parent = driver.getWindowHandle();
            System.out.println("Parent Window : " + parent);

            // The handles of all windows this driver opened
            Set<String> windowHandles = driver.getWindowHandles();
            Iterator<String> handleIterator = windowHandles.iterator();
            int closed = 0;
            while (handleIterator.hasNext()) {
                String childWindow = handleIterator.next();
                System.out.println("Child Windows in Iterator : " + childWindow);
                // Close every window that is not the parent
                if (!parent.equals(childWindow)) {
                    System.out.println(driver.switchTo().window(childWindow).getTitle());
                    driver.close();
                    closed++;
                }
            }

            // All pop-ups closed: back to the parent window
            driver.switchTo().window(parent);
            System.out.println("Switch to Parent Window : " + parent);
            Classic.check(Classic.live() || closed == 2, "the loop closed the two pop-ups");
            Classic.checkEquals(Set.of(parent), driver.getWindowHandles(), "only the parent window is left");
        } finally {
            driver.quit();
        }
    }
}
