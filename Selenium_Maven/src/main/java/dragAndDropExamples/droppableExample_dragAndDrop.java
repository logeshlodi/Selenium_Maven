package dragAndDropExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

public class droppableExample_dragAndDrop {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("https://jqueryui.com/droppable/");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		driver.switchTo().frame(0);
		
		WebElement from = driver.findElement(By.id("draggable"));
		
		WebElement to = driver.findElement(By.id("droppable"));
		
		//Creating Actions class for Keyboard & Mouse Interactions
		Actions builder = new Actions(driver);
		
		//Perform DragandDrop using ClickAndHold chained functions
		builder.dragAndDrop(from, to).release().build().perform();
		
		//Same that works without using release and build function
		//builder.dragAndDrop(from, to).perform();
		
		driver.quit();

	}

}
