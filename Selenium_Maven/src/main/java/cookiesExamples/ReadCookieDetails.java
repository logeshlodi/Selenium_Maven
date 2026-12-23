package cookiesExamples;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.Cookie;

public class ReadCookieDetails {

	public static void main(String[] args) {
		WebDriver driver;
		driver = new ChromeDriver();
		driver.get("http://demo.guru99.com/test/cookie/selenium_aut.php");
		
		/*
		 * driver.manage().getCookies(); // Return The List of all Cookies
		 * driver.manage().getCookieNamed(arg0); //Return specific cookie according to
		 * name driver.manage().addCookie(arg0); //Create and add the cookie
		 * driver.manage().deleteCookie(arg0); // Delete specific cookie
		 * driver.manage().deleteCookieNamed(arg0); // Delete specific cookie according
		 * Name driver.manage().deleteAllCookies(); // Delete all cookies
		 */
		
		
		// Input Email id and Password If you are already Register
		driver.findElement(By.name("username")).sendKeys("abc123");
		driver.findElement(By.name("password")).sendKeys("123xyz");
		driver.findElement(By.name("submit")).click();

		// create file named Cookies to store Login Information
		File file = new File("Cookies.data");
		try {
			// Delete old file if exists
			file.delete();
			file.createNewFile();
			FileWriter fileWrite = new FileWriter(file);
			BufferedWriter Bwrite = new BufferedWriter(fileWrite);

			// loop for getting the cookie information
			for (Cookie ck : driver.manage().getCookies()) {
				Bwrite.write((ck.getName() + ";" + ck.getValue() + ";" + ck.getDomain() + ";" + ck.getPath() + ";"
						+ ck.getExpiry() + ";" + ck.isSecure()));
				Bwrite.newLine();
				System.out.println("Domain : "+ck.getName() + ";" + ck.getValue() + ";" + ck.getDomain() + ";" + ck.getPath() + ";"
						+ ck.getExpiry() + ";" + ck.isSecure());
				/*
				 * System.out.println("Cookie Name: "+ck.getName());
				 * System.out.println("Cookie : "+ck);
				 * System.out.println("Cookie Value: "+ck.getValue());
				 * System.out.println("Cookie String: "+ck.toString());
				 * System.out.println("Buffered Write :"+Bwrite);
				 */
			}
			Bwrite.close();
			fileWrite.close();

			driver.quit();

		} catch (Exception ex) {
			ex.printStackTrace();
		}

	}
}