package waitConceptExamples;

import java.time.Duration;
import java.util.Date;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class ImplicitWait {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		//Configured the Chrome driver in Environment Variable so not call System.setProperty
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		//It applicable to all findElement and findElements only when there are no elements present
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(300));

		//Page load timeout is useful when we perform a performance test, 
		//It applicable to driver.get() and driver.navigate().to() methods in selenium
		driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(100));

		//setScriptTimeout method affects only JavaScript code executed with executeAsyncScript and nothing else. 
		//In particular, executeScript is not affected by it
		driver.manage().timeouts().setScriptTimeout(Duration.ofSeconds(100));
	
		// Loading a URL
		driver.get("https://www.redbus.in/");

		// Locating and typing in From text box. 
		WebElement fromTextBox= driver.findElement(By.id("src"));
		fromTextBox.sendKeys("Ban");

		System.out.println("Wait starts at :"+new Date());
		// Clicking on first search result
		driver.findElement(By.xpath("//li[@select-id='results[0]']")).click();
		System.out.println("Wait ends at:"+new Date());
		//Closing browser
		driver.quit();

	}

}
