package InterviewQuestions;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class UST_AutomationQuestion {

	public static void main(String[] args) throws InterruptedException {
		// TODO Auto-generated method stub

		System.setProperty("webdriver.chrome.driver",
				"D:\\Automation Dependency\\Dependency Jar Files\\Selenium Driver Packages\\Chrome\\chromedriver.exe");
		WebDriver driver = new ChromeDriver();
		driver.navigate().to("https://corp.advanceautoparts.com/home/default.aspx");
		driver.manage().window().maximize();

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));

		// To find parent window using getWindowHandle()
		String parentWindow = driver.getWindowHandle();
		System.out.println("Parent Window ID : " + parentWindow);


		WebElement shopnow = driver.findElement(By.xpath("//*[text()='Shop Now']"));
		shopnow.click();

		// To find all child window using getWindowHandles()
		Set<String> childWindows = driver.getWindowHandles();
		int childWindowsize = childWindows.size();
		System.out.println("No of Windows Opened: " + childWindowsize);
		System.out.println("All Opened Windows : " + childWindows);
		System.out.println("Parent URL: " + driver.getCurrentUrl());

		//Store all child window in List collections
		List<String> list = new ArrayList<String>(childWindows);
		driver.switchTo().window(list.get(1));
		System.out.println("Current URL: " + driver.getCurrentUrl());
		
		Thread.sleep(3000);

		WebElement replacementParts = driver.findElement(By.xpath("//*[text()='Replacement Parts']"));
		replacementParts.click();

		// WebElement offerPopUp = driver.findElement(By.xpath("//*[text()='No thanks']"));

		//		if(offerPopUp.isDisplayed() == true)
		//		{
		//			offerPopUp.click();
		//		}
		//
		driver.close();

		//Switch to Parent window after closing the child window
		driver.switchTo().window(list.get(0));

		driver.quit();

	}

}
