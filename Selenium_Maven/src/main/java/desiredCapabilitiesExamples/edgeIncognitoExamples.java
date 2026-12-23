package desiredCapabilitiesExamples;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

public class edgeIncognitoExamples {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		EdgeOptions options = new EdgeOptions();
		options.addArguments("InPrivate");
		WebDriver driver = new EdgeDriver(options);
		
		driver.get("https://chercher.tech");
		System.out.println(driver.getTitle());

	}

}
