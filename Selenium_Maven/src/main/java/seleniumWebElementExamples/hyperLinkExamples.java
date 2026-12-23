package seleniumWebElementExamples;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;


public class hyperLinkExamples {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.leafground.com/pages/Link.html");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

		WebElement clickHomeLink = driver.findElement(By.partialLinkText("Go to Home"));
		clickHomeLink.click();

		driver.navigate().back();

		//Where to navigate, while click the hyperlink
		WebElement wheretogo = driver.findElement(By.partialLinkText("supposed to go"));
		String whereToNavigate = wheretogo.getAttribute("href");
		System.out.println(whereToNavigate);

		//Verify Broken link verify using the getTitle
		WebElement brokenLink = driver.findElement(By.partialLinkText("I broken"));
		brokenLink.click();

		String currentURL = driver.getTitle();

		if(currentURL.contains("404"))
		{
			System.out.println("Link is broken");
		}
		else
		{
			System.out.println("Link is NOT broken");
		}

		driver.navigate().back();

		//Again click same link that already clicked --> Stale element exceptions occurred without creating the Webelement
		//clickHomeLink.click();
		
		WebElement clickHomeLink1 = driver.findElement(By.partialLinkText("Go to Home"));
		clickHomeLink1.click();

		driver.navigate().back();
		
		//Find No of Links in web page
		List<WebElement> allLinks = driver.findElements(By.tagName("a"));
		int NoofCount = allLinks.size();
		System.out.println("Number of HyperLinks : "+NoofCount);


		driver.quit();	

	}

}
