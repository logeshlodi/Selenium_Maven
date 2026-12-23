package framesHandlingExamples;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;


public class handlingIFrames_LetCode {

	public static void main(String[] args) {

		//Configured the Chrome driver in Environment Variable so not call System.setProperty
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Navigate to URL
		driver.get("https://letcode.in/frame");

		//To find all Frames count
		List<WebElement> totalFrames = driver.findElements(By.tagName("iframe")); 
		int allFrames = totalFrames.size();
		System.out.println("No of Frames : "+allFrames);

		//Switch to first frame
		driver.switchTo().frame("firstFr");

		WebElement firstName = driver.findElement(By.name("fname"));
		firstName.sendKeys("Logesh");

		WebElement secondName = driver.findElement(By.name("lname"));
		secondName.sendKeys("V");

		//Switch to Inner Frame
		driver.switchTo().frame(1);
		WebElement email = driver.findElement(By.name("email"));
		email.sendKeys("log@gmail.com");

		//driver.switchTo().defaultContent();//Stale exception occurs,because before have one frame but it goes to defaultContent()

		//Switching back form the Inner Frame append the data
		driver.switchTo().parentFrame();
		firstName.sendKeys("Lodi");

		driver.switchTo().defaultContent();

		driver.quit();

	}

}
