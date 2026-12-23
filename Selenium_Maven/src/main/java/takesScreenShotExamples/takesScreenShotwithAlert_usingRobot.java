package takesScreenShotExamples;

import java.awt.AWTException;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.imageio.ImageIO;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;


public class takesScreenShotwithAlert_usingRobot {

	public static void main(String[] args) throws IOException, AWTException {
		// TODO Auto-generated method stub

		// Initialize browser
		WebDriver driver = new ChromeDriver();

		//navigate to url
		driver.get("https://demoqa.com/alerts");

		WebElement clickAlert = driver.findElement(By.xpath("//*[@id ='alertButton']"));
		clickAlert.click();
		Alert simpleAlert = driver.switchTo().alert();

		String timestamp = new SimpleDateFormat("dd_MMM_yyyy HH_mm_ss").format(new Date());
		String extension = ".png";
		
		Robot robot = new Robot();
		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		Rectangle rectangle= new Rectangle(screenSize);
		BufferedImage source = robot.createScreenCapture(rectangle);
		File destination = new File("D:\\Java Workplace\\Selenium_WithoutMaven\\ScreenShots\\TakesFullScreenshotwithAlert_"+timestamp+extension);

		// capture screenshot and store the image		
		ImageIO.write(source, "png" , destination);		
		
		simpleAlert.accept();

		//closing the webdriver
		driver.quit();

	}

}
