package Selenium_Maven;

import org.openqa.selenium.WebDriver;
//import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.remote.RemoteWebDriver;

import io.github.bonigarcia.wdm.WebDriverManager;


public class seleniumBasics {


	public static void main(String[] args) {
		// declaration and instantiation of objects/variables
		//System.setProperty("webdriver.gecko.driver","E:\\Selenium Automation\\Selenium Driver Packages\\Firefox\\geckodriver.exe");
		//WebDriver driver = new FirefoxDriver();
		//comment the above 2 lines and uncomment below 2 lines to use Chrome
		//System.setProperty("webdriver.chrome.driver","D:\\Selenium Automation\\Dependency Jar Files\\Selenium Driver Packages\\Chrome\\chromedriver.exe");
		//WebDriverManager.chromedriver().setup();
		
		
		RemoteWebDriver driver = new ChromeDriver();

		String baseUrl = "http://demo.guru99.com/test/newtours/";
		String expectedTitle = "Welcome: Mercury Tours";
		String actualTitle = "";

		// launch Fire fox and direct it to the Base URL
		driver.get(baseUrl);

		//Get the title of the google page and print it on the console
		String title = driver.getTitle();
		System.out.println("the title of the page is :"+ title);
		//Get the URL of the google page and print it on the console
		String currentUrl = driver.getCurrentUrl();
		System.out.println("the URL of the page is :"+ currentUrl);
		//Get the source code of the google page and print it on the console
		String pageSource = driver.getPageSource();
		System.out.println("the source code of the page is :"+ pageSource);
		//Halt the program execution for 2 seconds
		//Thread.sleep(2000);

		System.out.println("------------------------------------------------------------------------------------------");
		

		// get the actual value of the title
		actualTitle = driver.getTitle();

		/*
		 * compare the actual title of the page with the expected one and print
		 * the result as "Passed" or "Failed"
		 */
		if (actualTitle.contentEquals(expectedTitle)){
			System.out.println("Test Passed!");
		} else {
			System.out.println("Test Failed");
		}

		System.out.println("user.dir: "+System.getProperty("user.dir"));

		// Fetches the property set with 'home' key
		System.out.println("home: "+System.getProperty("home"));
		// Resulting in Null as no property is present

		// Printing 'name of Operating System'
		System.out.println("os.name: "+System.getProperty("os.name"));

		// Printing 'JAVA Runtime version'
		System.out.println("version: "+System.getProperty("java.runtime.version" ));

		// Printing 'name' property
		System.out.println("name: "+System.getProperty("name" ));

		//close Fire fox
		driver.quit();

		// terminate the program
		System.exit(0);

	}

}