package practiceSelenium;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.io.FileHandler;

public class SeleniumScreenShot {

	public static void main(String[] args) throws IOException {
		// TODO Auto-generated method stub

		WebDriver driver = new ChromeDriver();
		
		driver.get("https://www.lambdatest.com/selenium-playground/");
		
		File filesrc = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
		
		File filedest = new File("./snaps/img");
		
		String datetime = new SimpleDateFormat("yyyyMMdd HHmmss").format(new Date());
		
		String extension = ".png";
		
        FileHandler.copy(filesrc, new File(filedest + datetime + extension));
        
        driver.quit();
		
	}

}
