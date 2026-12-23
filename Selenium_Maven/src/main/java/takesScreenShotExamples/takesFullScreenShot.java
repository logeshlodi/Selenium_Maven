package takesScreenShotExamples;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;


import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.io.FileHandler;

public class takesFullScreenShot {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		// Initialize browser
		WebDriver driver = new ChromeDriver();

		//navigate to url
		driver.get("https://demoqa.com/alerts");

		//		WebElement clickAlert = driver.findElement(By.xpath("//*[@id ='alertButton']"));
		//		clickAlert.click();
		//		Alert simpleAlert = driver.switchTo().alert();
		//		simpleAlert.accept();


		//Take the screenshot
		File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

		//Copy the file to a location and use try catch block to handle exception
		try {

			// Open the current date and time
			String timestamp = new SimpleDateFormat("dd_MMM_yyyy HH_mm_ss").format(new Date());
			String extension = ".png";
			//FileHandler class is inbuilt in Selenium WebDriver
			FileHandler.copy(screenshot, new File("D:\\Java Workplace\\Selenium_WithoutMaven\\ScreenShots\\TakesFullScreenshot_"+timestamp+extension));

		} catch (IOException e) {
			System.out.println(e.getMessage());
		}

		//closing the webdriver
		driver.quit();		


	}

}
