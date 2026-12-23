package dragAndDropExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

public class selectableExample_keyDown {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("https://jqueryui.com/selectable/");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		driver.switchTo().frame(0);
		
		List<WebElement> selectableList = driver.findElements(By.xpath("//ol[@id='selectable']/li"));
		int listSize = selectableList.size();
		System.out.println("No of Selectable : "+listSize);
	    
		Actions builder = new Actions(driver);
		builder.keyDown(Keys.CONTROL)
		.click(selectableList.get(0))
		.click(selectableList.get(1))
		.click(selectableList.get(2))
		.click(selectableList.get(6))
		.perform();
		
		driver.quit();

	}

}
