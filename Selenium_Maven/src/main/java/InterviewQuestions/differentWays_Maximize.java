package InterviewQuestions;

import java.time.Duration;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class differentWays_Maximize {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ChromeOptions options = new ChromeOptions();
		options.addArguments("==start-maximized");
		
		WebDriver driver = new ChromeDriver();

		// Load app
		driver.get("http://www.leafground.com");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		//driver.manage().window().maximize();
		
		
		Dimension dimension = new Dimension(800, 500);
		
		driver.manage().window().setSize(dimension);
	}

}
