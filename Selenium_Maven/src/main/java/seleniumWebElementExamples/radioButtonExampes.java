package seleniumWebElementExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class radioButtonExampes {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.leafground.com/pages/radio.html");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		WebElement firstRadioButton = driver.findElement(By.id("yes"));
		firstRadioButton.click();
		
		WebElement button1 = driver.findElement(By.xpath("//*[@id=\"contentblock\"]/section/div[2]/div/div/label[2]/input"));
		WebElement button2 = driver.findElement(By.xpath("//*[@id=\"contentblock\"]/section/div[2]/div/div/label[3]/input"));
		
		boolean radioButton1 = button1.isSelected();
		boolean radioButton2 = button2.isSelected();
		System.out.println("First Radio Button is Selected : "+radioButton1);
		System.out.println("Second Radio Button is Selected : "+radioButton2);
		
		WebElement selectAge = driver.findElement(By.name("age"));
		selectAge.click();
		
		driver.quit();

	}

}
