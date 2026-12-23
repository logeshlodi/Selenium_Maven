package InterviewQuestions;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.time.Duration;


import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class differentWays_Refresh {

	public static void main(String[] args) throws AWTException {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.leafground.com");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		//Refresh Command
		driver.navigate().refresh();
		
		//Get Current Url
		driver.get(driver.getCurrentUrl());
		
		//JavaScript Executor
		JavascriptExecutor executor = (JavascriptExecutor) driver;
		executor.executeScript("location.reload()"); //history.go(0)
		
		//Robot Class
		Robot robot = new Robot();
		robot.keyPress(KeyEvent.VK_F5);
		robot.keyRelease(KeyEvent.VK_F5);
		
		driver.quit();

	}

}
