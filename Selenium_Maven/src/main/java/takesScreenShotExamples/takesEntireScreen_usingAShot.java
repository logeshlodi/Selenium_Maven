package takesScreenShotExamples;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import ru.yandex.qatools.ashot.AShot;
import ru.yandex.qatools.ashot.Screenshot;
import ru.yandex.qatools.ashot.shooting.ShootingStrategies;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class takesEntireScreen_usingAShot {

	public static void main(String[] args) throws IOException {
		// TODO Auto-generated method stub

		// Initialize browser
		WebDriver driver = new ChromeDriver();

		//navigate to url
		driver.get("https://demoqa.com/alerts");

		WebElement clickAlert = driver.findElement(By.xpath("//*[@id ='alertButton']"));
		clickAlert.click();
		Alert simpleAlert = driver.switchTo().alert();
		simpleAlert.accept();

		String timestamp = new SimpleDateFormat("dd_MMM_yyyy HH_mm_ss").format(new Date());
		String extension = ".png";

		// capture screenshot and store the image
		Screenshot s=new AShot().shootingStrategy(ShootingStrategies.viewportPasting(1000)).takeScreenshot(driver);//(driver.Element) used to takes particular element Screenshot
		ImageIO.write(s.getImage(),"PNG",new File("D:\\Java Workplace\\Selenium_WithoutMaven\\ScreenShots\\TakesFullScreenshot_"+timestamp+extension));

		//closing the webdriver
		driver.quit();

	}

}
