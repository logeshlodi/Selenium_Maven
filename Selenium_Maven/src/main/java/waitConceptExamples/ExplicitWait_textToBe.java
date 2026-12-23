package waitConceptExamples;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ExplicitWait_textToBe {

	public static void main(String[] args) throws InterruptedException {
		// TODO Auto-generated method stub
		
		//Configured the Chrome driver in Environment Variable so not call System.setProperty
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Navigate to URL
		driver.get("http://www.leafground.com/pages/TextChange.html");
		
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		
		Boolean textVisible = wait.until(ExpectedConditions.textToBe(By.id("btn"), "Click ME!"));
		System.out.println("Text is Visible : "+textVisible);
		
		WebElement simpleAlert = driver.findElement(By.xpath("//*[text()='Click ME!']"));
		simpleAlert.click();
		
		
		Alert alert = driver.switchTo().alert();
		Thread.sleep(1000);
		alert.accept();
		
		
		driver.quit();

	}

}
