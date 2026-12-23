package cookiesExamples;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.Date;
import java.util.StringTokenizer;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class useStoredCookie {

	public static void main(String[] args) {
		WebDriver driver;
		//System.setProperty("webdriver.chrome.driver", "G://chromedriver.exe");
		driver = new ChromeDriver();
		try {

			File file = new File("Cookies.data");
			FileReader fileReader = new FileReader(file);
			BufferedReader Buffreader = new BufferedReader(fileReader);
			String strline;
			while ((strline = Buffreader.readLine()) != null) {
				StringTokenizer token = new StringTokenizer(strline, ";");
				while (token.hasMoreTokens()) {
					String name = token.nextToken();
					System.out.println(name);
					String value = token.nextToken();
					System.out.println(value);
					String domain = token.nextToken();
					System.out.println(domain);
					String path = token.nextToken();
					System.out.println(path);
					Date expiry = null;

					String val;
					if (!(val = token.nextToken()).equals("null")) {
						expiry = new Date();
						System.out.println(expiry);
					}
					Boolean isSecure = new Boolean(token.nextToken()).booleanValue();
					System.out.println(isSecure);
					Cookie ck = new Cookie(name, value, domain, path, expiry, isSecure);
					System.out.println(ck);
					driver.manage().addCookie(ck); // This will add the stored cookie to your current session
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		driver.get("http://demo.guru99.com/test/cookie/selenium_aut.php");
	}
}