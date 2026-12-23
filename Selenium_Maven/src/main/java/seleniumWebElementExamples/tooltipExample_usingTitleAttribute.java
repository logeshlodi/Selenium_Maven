package seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class tooltipExample_usingTitleAttribute {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		//driver.get("https://jqueryui.com/tooltip/");
		
		driver.get("https://seleniumpractise.blogspot.com/2019/09/bootstrap-tooltip-in-selenium.html#");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		//driver.switchTo().frame(0);
		
		//String tooltip = driver.findElement(By.id("age")).getAttribute("title"); //Using tittle attribute
		//System.out.println("Tooltip Present is : "+tooltip);
		
		String tooltip = driver.findElement(By.linkText("Hover over me")).getAttribute("data-original-title");
		System.out.println("Tooltip Present is : "+tooltip);
		
		
		driver.quit();

	}

}
