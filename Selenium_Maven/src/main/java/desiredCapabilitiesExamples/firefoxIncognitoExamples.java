package desiredCapabilitiesExamples;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;


public class firefoxIncognitoExamples {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		/*
		 * This FirefoxProfile is configured, then it displays all bookmarks & extensions 
		 * FirefoxProfile firefoxProfile = new FirefoxProfile(new File(
		 * "C:\\Users\\HP\\AppData\\Roaming\\Mozilla\\Firefox\\Profiles\\oescc9go.default-release-1632288571965")); //Firefox Profile Path
		 * firefoxProfile.setPreference("browser.private.browsing.autostart",true);
		 */
		
		FirefoxOptions firefoxoptions = new FirefoxOptions();
		firefoxoptions.addArguments("-private-window");

		WebDriver driver = new FirefoxDriver(firefoxoptions);
		driver.get("https://chercher.tech");
		System.out.println(driver.getTitle());
		

	}

}
