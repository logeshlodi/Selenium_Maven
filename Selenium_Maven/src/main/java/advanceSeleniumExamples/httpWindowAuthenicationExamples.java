package advanceSeleniumExamples;

import java.io.File;

import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class httpWindowAuthenicationExamples {

	public static void main(String[] args) {
		
	
	ChromeOptions options = new ChromeOptions();
	options.addExtensions(new File("Extension/httpWindowAuthenication.crx"));
	ChromeDriver driver = new ChromeDriver(options);
	
	//C:\Users\HP\AppData\Local\Google\Chrome\User Data\Default\Extensions\enhldmjbphoeibbpdhmjkchohnidgnah -> Path that contains crx file
		
	driver.get("chrome-extension://enhldmjbphoeibbpdhmjkchohnidgnah/popin.html");
	driver.findElement(By.id("url")).sendKeys("https://the-internet.herokuapp.com/basic_auth");
	driver.findElement(By.id("username")).sendKeys("admin");
	driver.findElement(By.id("password")).sendKeys("admin");
	driver.findElement(By.xpath("//button[.='Add']")).click();
	driver.get("https://the-internet.herokuapp.com/basic_auth");
	
	

	}

}
