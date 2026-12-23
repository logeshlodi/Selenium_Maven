package InterviewQuestions;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class inputWithoutSendKeysExample {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.google.co.in");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		
		//Method 1
		WebElement searchBox = driver.findElement(By.name("q"));
		
		JavascriptExecutor executor = (JavascriptExecutor) driver;
		
		//executor.executeScript("document.getElementsByName('q')[0].value='Theni'", "");
		
		executor.executeScript("arguments[0].value='Theni'", searchBox);
		
		//Method 2 without SendKeys, we have achieve using Robot class
		

	}

}
