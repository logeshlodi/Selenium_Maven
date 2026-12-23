package advanceSeleniumExamples;

import java.io.File;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class fileDownloadExamples {

	public static void main(String[] args) throws InterruptedException {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.leafground.com/pages/download.html");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		
		WebElement downloadExcel = driver.findElement(By.partialLinkText("Download Excel"));
		downloadExcel.click();
		
		WebElement downloadPDF= driver.findElement(By.partialLinkText("Download PDF"));
		downloadPDF.click();
		
		driver.navigate().back();
		//Need to automate the PDF download
		
		WebElement downloadText= driver.findElement(By.partialLinkText("Download Text"));
		downloadText.click();
		
		driver.navigate().back();
		//Need to automate the Text download
		
		Thread.sleep(3000);
		
		File fileLocation = new File("C:\\Users\\HP\\Downloads");
		
		File[] totalfiles = fileLocation.listFiles();
		
		for (File file : totalfiles) {
			
			if(file.getName().equals("testleaf.xlsx"))
			{
				System.out.println("File is Present");
				break;
			}
			else {
				System.out.println("File is Not Present");
			}
		}
		
		
		driver.quit();
	}
}