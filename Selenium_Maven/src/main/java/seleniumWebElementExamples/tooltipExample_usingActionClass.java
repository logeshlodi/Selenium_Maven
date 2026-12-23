package seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class tooltipExample_usingActionClass {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		// Create a new instance of the Firefox driver
		WebDriver driver = new ChromeDriver();

		// CASE 2 : Using Actions class method
		driver.get("https://demoqa.com/tool-tips");

		System.out.println("demoqa webpage Displayed");

		// Maximise browser window
		driver.manage().window().maximize();
		
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

		// Instantiate Action Class
		Actions actions = new Actions(driver);

		// Retrieve WebElement
		WebElement element = driver.findElement(By.id("toolTipTextField"));

		// Use action class to mouse hover
		actions.moveToElement(element).perform();
		
		wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[text()='You hovered over the text field']")));

		WebElement toolTip = driver.findElement(By.xpath("//*[text()='You hovered over the text field']"));

		// To get the tool tip text and assert
		String toolTipText = toolTip.getText();
		System.out.println("toolTipText-->" + toolTipText);

		// Verification if tooltip text is matching expected value
		if (toolTipText.equalsIgnoreCase("You hovered over the text field")) {
			System.out.println("Pass* : Tooltip matching expected value");
		} else {
			System.out.println("Fail : Tooltip NOT matching expected value");
		}

		// Close the main window
		driver.close();
	}
}