package waitConceptExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ExplicitWait_presenceOfElementLocated {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		//Configured the Chrome driver in Environment Variable so not call System.setProperty
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Navigate to URL
		driver.get("http://www.leafground.com/pages/appear.html");
		
				
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		
		Boolean textVisible = wait.until(ExpectedConditions.textToBe(By.xpath("//*[contains(text(),'Voila')]"), "Voila! I'm here Guys"));
		System.out.println("Text is Visible : "+textVisible);
		
		WebElement text = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(),'Voila')]")));
		System.out.println("Get the Text : "+text.getText());
		
		driver.quit();

	}

}
