package desiredCapabilitiesExamples;

import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class runInExistingBrowserExamples {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		ChromeOptions options = new ChromeOptions();
		options.setExperimentalOption("debuggerAddress", "localhost:55488");
		
		
		ChromeDriver driver = new ChromeDriver();
		
		//Capabilities Interface is used not Desired Capabilities
		Capabilities capabilities = driver.getCapabilities();
		Map<String, Object> map = capabilities.asMap();
		
		map.forEach((key, value) -> {
			System.out.println("Key "+key+ "Value "+value);
		});


		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.leafground.com/pages/Edit.html");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		WebElement email = driver.findElement(By.id("email"));
		email.sendKeys("lodi@gmail.com");
		
		WebElement appendText = driver.findElement(By.xpath("//input[contains(@value,'Append')]"));
		appendText.sendKeys("Text"+Keys.TAB);
		
		WebElement getText = driver.findElement(By.xpath("//input[contains(@value,'TestLeaf')]"));
		String text = getText.getAttribute("value");
		System.out.println("Get the Text in Textbox : "+text);
		
		WebElement clearText = driver.findElement(By.xpath("//input[contains(@value,'Clear')]"));
		clearText.clear();
		
		WebElement disabledText = driver.findElement(By.xpath("//label[starts-with(text(),'Confirm')]"));
		boolean textBoxDisable = disabledText.isEnabled();
		System.out.println("Text Disable is : "+textBoxDisable);
		
		//driver.quit();

	}

}
