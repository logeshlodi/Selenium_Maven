package InterviewQuestions;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class differentWays_GoogleSearch {

	public static void main(String[] args) throws AWTException {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.google.co.in");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		WebElement searchBox = driver.findElement(By.name("q"));
		
		//Method 1
		//searchBox.sendKeys("Theni" + Keys.ENTER);
		
		//Method 2
		//searchBox.sendKeys("Theni \n");
		
		//Method 3
		//searchBox.sendKeys("Theni");
		//searchBox.submit();		
		
		//Method 4
		searchBox.sendKeys("Theni");
		
		Robot robot = new Robot();
		robot.keyPress(KeyEvent.VK_ENTER);
		robot.keyRelease(KeyEvent.VK_ENTER);



		
		

	}

}
