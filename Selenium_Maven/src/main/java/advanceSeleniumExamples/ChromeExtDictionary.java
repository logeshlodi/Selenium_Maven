package advanceSeleniumExamples;

import java.io.File;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.Select;

public class ChromeExtDictionary {

	public static void main(String[] args) throws InterruptedException {
		// TODO Auto-generated method stub
		
		ChromeOptions opt = new ChromeOptions();
        opt.addExtensions(new File("Extension/ChromeExtDictionary.crx"));
        ChromeDriver driver = new ChromeDriver(opt);
        getData(driver);
        // option
        driver.get("chrome-extension://mgijmajocgfcbeboacabfgobmjgjcoja/options.html");
        WebElement lanSel = driver.findElement(By.id("language-selector"));
        new Select(lanSel).selectByVisibleText("Hindi");
        driver.findElement(By.id("save-btn")).click();
        getData(driver);

    }

    private static void getData(ChromeDriver driver) throws InterruptedException {
        // popup page
        driver.get("chrome-extension://mgijmajocgfcbeboacabfgobmjgjcoja/browser_action.html");
        driver.findElement(By.id("query-field")).sendKeys("define");
        driver.findElement(By.id("define-btn")).click();
        Thread.sleep(5000);
        String text = driver.findElement(By.className("headword")).getText();
        System.out.println(text);

	}

}
