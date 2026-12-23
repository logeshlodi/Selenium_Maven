package waitConceptExamples;


import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ExplicitWait_alertIsPresent {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		//Configured the Chrome driver in Environment Variable so not call System.setProperty
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Navigate to URL
		driver.get("https://letcode.in/waits");
		
		WebElement simpleAlert = driver.findElement(By.id("accept"));
		simpleAlert.click();
		
		//Wait for Alert for 30secs, if it is 10Secs throws exceptionSS
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		Alert alert = wait.until(ExpectedConditions.alertIsPresent());

		//Alert accept = driver.switchTo().alert();
		alert.accept();
		
		driver.quit();

	}

}