package desiredCapabilitiesExamples;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;


public class chromeIncognitoExamples {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--incognito");
        
		/* DesiredCapabilities not required in 4.0 version, chrome function is not available
		 * DesiredCapabilities capabilities = DesiredCapabilities.chrome();
		 * capabilities.setCapability(ChromeOptions.CAPABILITY, options);
		 */
        WebDriver driver = new ChromeDriver(options);
        driver.get("https://chercher.tech");
        System.out.println(driver.getTitle());

	}

}
