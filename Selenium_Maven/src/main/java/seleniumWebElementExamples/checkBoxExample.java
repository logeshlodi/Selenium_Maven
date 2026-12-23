package seleniumWebElementExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class checkBoxExample {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.leafground.com/pages/checkbox.html");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		WebElement java = driver.findElement(By.xpath("//*[text()='Java']/input"));
		java.click();
		
		WebElement SQL = driver.findElement(By.xpath("//*[text()='SQL']/input"));
		SQL.click();
		
		//Check the checkbox is selected or not
		WebElement Selenium = driver.findElement(By.xpath("//*[text()='Selenium']/input"));
		boolean seleniumIsSelected = Selenium.isSelected();
		System.out.println("Checkbox is Seletcted or not : "+seleniumIsSelected);
		
		//Deselect Selected Checkbox
		WebElement firstCheckbox = driver.findElement(By.xpath("//*[text()='Not Selected']/input"));
		if(firstCheckbox.isSelected())
		{
			firstCheckbox.click();
		}
		
		WebElement secondCheckbox = driver.findElement(By.xpath("//*[text()='I am Selected']/input"));
		if(secondCheckbox.isSelected())
		{
			secondCheckbox.click();
		}
		
		
		//Select All Checkbox
		List<WebElement> checkAll = driver.findElements(By.xpath("//*[contains(text(),'Option')]/input"));
		for (WebElement checkAllCheckBox : checkAll) {
			checkAllCheckBox.click();
		}
		
		driver.quit();
		
	}

}
