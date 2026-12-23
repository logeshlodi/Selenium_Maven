package dragAndDropExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

public class sortableExample {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("https://jqueryui.com/sortable/");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

		driver.switchTo().frame(0);

		List<WebElement> sortableList = driver.findElements(By.xpath("//ul[@id='sortable']/li"));
		int listSize = sortableList.size();
		System.out.println("No of Selectable : "+listSize);

		Actions builder = new Actions(driver);
		builder.clickAndHold(sortableList.get(1))
		.moveToElement(sortableList.get(0))
		.perform();


		driver.quit();

	}

}
