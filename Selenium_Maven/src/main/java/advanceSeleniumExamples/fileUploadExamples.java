package advanceSeleniumExamples;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

public class fileUploadExamples {

	public static void main(String[] args) throws AWTException, InterruptedException {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.leafground.com/pages/upload.html");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		//To click the File Upload button
		Actions builder = new Actions(driver);
		WebElement fileUpload = driver.findElement(By.name("filename"));
		Thread.sleep(3000);
		builder.moveToElement(fileUpload).click().build().perform();

		
		String file = "C:\\Users\\HP\\Downloads\\testleaf.xlsx";
		
		//StringSelection used to transfer the string
		StringSelection selection = new StringSelection(file);
		
		//This is used to copy the string in the clipboard
		Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
		
		//Paste the string and click Enter to upload the file 
		Robot robot = new Robot();
		robot.keyPress(KeyEvent.VK_CONTROL);
		robot.keyPress(KeyEvent.VK_V);
		robot.keyRelease(KeyEvent.VK_V);
		robot.keyRelease(KeyEvent.VK_CONTROL);		
		Thread.sleep(3000);
		
		robot.keyPress(KeyEvent.VK_ENTER);
		robot.keyRelease(KeyEvent.VK_ENTER);
		Thread.sleep(3000);
		
		driver.quit();
	}

}
