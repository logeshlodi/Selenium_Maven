package seleniumWebElementExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class autoCompletionExamples {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.leafground.com/pages/autoComplete.html");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		WebElement enterOptions = driver.findElement(By.id("tags"));
		enterOptions.sendKeys("s");
		
		
		List<WebElement> multipleOptions  = driver.findElements(By.xpath("//ul[@id='ui-id-1']/li"));
		System.out.println("No of Options : "+multipleOptions.size());
		
		for (WebElement webElement : multipleOptions) {
		 String options =	webElement.getText().toString();
		 System.out.println(options);
			if(options.equals("Web Services"))
			{
				webElement.click();
				break;
			}
		}
		
		
		driver.quit();
		

	}

}
