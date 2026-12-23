package InterviewQuestions;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.PageFactory;

public class activeElementExamples {

	static WebElement q;
	
	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.google.co.in");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		//Method 1
		driver.switchTo().activeElement().sendKeys("Theni \n");
		
		//Method 2
		driver.get("http://www.google.co.in");
		
		PageFactory.initElements(driver, activeElementExamples.class);
		q.sendKeys("Theni \n");
		

	}

}
