package dragAndDropExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

public class Example_moveToElement {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("https://www.reliancedigital.in/");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		
			
		WebElement goToMobile = driver.findElement(By.xpath("//*[.='MOBILES & TABLETS']"));	
		
		//Creating Actions class for Keyboard & Mouse Interactions
		Actions builder = new Actions(driver);
		
		//Perform DragandDrop using ClickAndHold chained functions
		builder.moveToElement(goToMobile).build().perform();
		
		WebElement appleMobiles = driver.findElement(By.linkText("Mobile Accessories"));
		appleMobiles.click();
		
		
		//driver.quit();

	}

}
