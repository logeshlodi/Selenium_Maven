package dragAndDropExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

public class draggableExample_dragAndDropBy {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("https://jqueryui.com/draggable/");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		driver.switchTo().frame(0);
		
		WebElement target = driver.findElement(By.id("draggable"));
		int x = target.getLocation().getX();
		int y = target.getLocation().getY();

		System.out.printf("XOffset : %d YOffset : %d",x,y);
		
		//Creating Actions class for Keyboard & Mouse Interactions
		Actions builder = new Actions(driver);
		
		//Perform DragandDrop using ClickAndHold chained functions
		builder.dragAndDropBy(target, x+30, y+70).release().build().perform();
		
		//Same that works without using release and build functions
		//builder.dragAndDropBy(target, x+30, y+70).perform();

		
		driver.quit();


	}

}
