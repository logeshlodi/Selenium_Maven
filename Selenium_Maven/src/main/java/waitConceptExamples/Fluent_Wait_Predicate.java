package waitConceptExamples;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.FluentWait;
import com.google.common.base.Predicate;

public class Fluent_Wait_Predicate {

	public static void main(String[] args) {
		// TODO Auto-generated method stubWebDriver driver = new FirefoxDriver();

		// Start browser

		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		driver.get("http://seleniumpractise.blogspot.in/2016/08/how-to-use-explicit-wait-in-selenium.html");

		// Click on timer so clock will start

		driver.findElement(By.xpath("//button[text()='Click me to start timer']")).click();

		FluentWait<WebDriver> wait = new FluentWait<WebDriver>(driver);
		wait.pollingEvery(Duration.ofSeconds(30));
		wait.withTimeout(Duration.ofSeconds(30));
		wait.ignoring(NoSuchElementException.class); // make sure that this exception is ignored

		Predicate<WebDriver> predicate = new Predicate<WebDriver>() {

			public boolean apply(WebDriver arg0) {

				// find the element

				WebElement ele = arg0.findElement(By.xpath("//p[@id='demo']"));

				// Will capture the inner Text and will compare will WebDriver

				// If condition is true then it will return the element and wait will be over

				if (ele.getAttribute("innerHTML").equalsIgnoreCase("WebDriver")) {

					System.out.println("Value is >>> " + ele.getAttribute("innerHTML"));

					// return ele;
					return true;

				}

				// If condition is not true then it will return null and it will keep checking
				// until condition is not true

				else {
					System.out.println("Value is >>> " + ele.getAttribute("innerHTML"));

					return false;

				}

			}

		};

		// wait.until(predicate);

		driver.quit();
	}
}