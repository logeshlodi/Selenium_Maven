package takesScreenShotExamples;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;


import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.io.FileHandler;


public class takesparticularElementScreenShot {

	public static void main(String[] args) throws IOException {
		// TODO Auto-generated method stub

		//Configured the Chrome driver in Environment Variable so not call System.setProperty
		WebDriver driver = new ChromeDriver();

		//navigate to url
		driver.get("https://demoqa.com");
		
		driver.manage().window().maximize();

		// Locate the element on the web page
		WebElement logo = driver.findElement(By.xpath("//*[@id='app']/header/a/img"));

		// Get screenshot of logo
		File screenshot = ((TakesScreenshot) logo).getScreenshotAs(OutputType.FILE);
		
		// Open the current date and time
		String timestamp = new SimpleDateFormat("dd_MMM_yyyy HH_mm_ss").format(new Date());
		String extension = ".png";


		//Save cropped Image at destination location physically.
		//FileHandler class is inbuilt in Selenium WebDriver
		FileHandler.copy(screenshot, new File("D:\\Java Workplace\\Selenium_WithoutMaven\\ScreenShots\\TakesParticularElementScreenshot_"+timestamp+extension));

		driver.quit();

	}

}
