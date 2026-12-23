package takesScreenShotExamples;

import java.io.File;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class cropParticularElement {

	public static void main(String[] args) throws IOException {
		// TODO Auto-generated method stub

		//Configured the Chrome driver in Environment Variable so not call System.setProperty
		WebDriver driver = new ChromeDriver();

		//navigate to url
		driver.get("https://demoqa.com");

		driver.manage().window().maximize();

		// Locate the element on the web page
		WebElement logo = driver.findElement(By.xpath("//*[@id='app']/header/a/img"));

		// Get screenshot of the visible part of the web page
		File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

		// Convert the screenshot into BufferedImage
		BufferedImage fullScreen = ImageIO.read(screenshot);

		//Find location of the webelement logo on the page
		Point location = logo.getLocation();

		//Find width and height of the located element logo
		int width = logo.getSize().getWidth();
		int height = logo.getSize().getHeight();

		//cropping the full image to get only the logo screenshot
		BufferedImage logoImage = fullScreen.getSubimage(location.getX(), location.getY(),
				width, height);
		ImageIO.write(logoImage, "png", screenshot);

		// Open the current date and time
		String timestamp = new SimpleDateFormat("dd_MMM_yyyy__hh_mm_ss").format(new Date());
		String extension = ".png";

		//Save cropped Image at destination location physically.
		//FileUtils class comes from common.io need to include separately for this feature
		FileUtils.copyFile(screenshot, new File("D:\\Java Workplace\\Selenium_WithoutMaven\\ScreenShots\\CropParticularElement_"+timestamp+extension));

		driver.quit();


	}

}
