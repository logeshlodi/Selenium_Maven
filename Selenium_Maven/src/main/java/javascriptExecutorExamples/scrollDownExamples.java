package javascriptExecutorExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class scrollDownExamples {

	public static void main(String[] args) throws InterruptedException {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.echoecho.com/htmlforms11.htm");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		//Scroll to some position, both scroll & scrollBy works same
		JavascriptExecutor executor = (JavascriptExecutor)driver;
		executor.executeScript("window.scroll(0,450)", ""); //x,y here y is 450 to scroll down to particular position
		Thread.sleep(3000);
		executor.executeScript("window.scrollBy(0,-450)", ""); //negative is used to scroll up 
		Thread.sleep(3000);
		
		//Scrolling to Bottom of a pages
		executor.executeScript("window.scrollTo(0, document.body.scrollHeight)", "");
		Thread.sleep(3000);
		
		//Scrolling to Top of a pages
		executor.executeScript("window.scroll(0,0)", "");
		Thread.sleep(3000);
		
		//Scroll to a particular position where an element is present
		WebElement link = driver.findElement(By.linkText("online tool"));
		executor.executeScript("arguments[0].scrollIntoView(true)", link);
		Thread.sleep(3000);
		
		driver.quit();

	}

}
