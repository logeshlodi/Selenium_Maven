package dynamicTablesExamples;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

public class dynamicTable_TestLeaf {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		System.setProperty("webdriver.chrome.driver",
				"E:\\Selenium Automation\\Dependency Jar Files\\Selenium Driver Packages\\Chrome\\chromedriver.exe");
		WebDriver driver=new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Navigate to URL
		driver.get("http://www.leafground.com/pages/table.html");

		// To find the Table
		WebElement findTable = driver.findElement(By.id("table_id"));

		// To find the Header details using the Table
		List<WebElement> tableHeader = findTable.findElements(By.tagName("th"));
		int headerSize =tableHeader.size();
		System.out.println("No of Table Headers : "+headerSize);

		for (WebElement headerElement : tableHeader) {

			String headerValue = headerElement.getText();
			System.out.println("Header Value : "+headerValue);

		}

		// To find Row details and No of Rows available
		List<WebElement> allrows = driver.findElements(By.cssSelector("tbody tr"));
		int rowSize =allrows.size();
		System.out.println("No of Table Rows : "+rowSize);

		for (WebElement rowElement : allrows) {

			String rowValue = rowElement.getText();
			System.out.println("Row Values are : "+rowValue);

		}

		// To find Column details and No of Columns available
		List<WebElement> allcolumns = driver.findElements(By.tagName("td"));
		int columnSize =allcolumns.size();
		System.out.println("No of Table Columns : "+columnSize);

		for (WebElement columnElement : allcolumns) {

			String columnValue = columnElement.getText();
			System.out.println("Column Value is : "+columnValue);

		}


		//To check the Vital Task checkbox by finding the string values in rows
		String scolumnValue = "Learn to interact with Elements"; //String Value is populated by excal sheet in future

		for(int i=2; i <= rowSize; i++)
		{
			String sValue=null;

			sValue = driver.findElement(By.xpath("//table/tbody/tr["+i+"]/td[1]")).getText(); //Iterate the all rows in the loop
			System.out.println(sValue);
			if(sValue.equalsIgnoreCase(scolumnValue))
			{
				
				WebElement checkboxByText = driver.findElement(By.xpath("//tbody/tr["+i+"]/td[3]/input[1]"));
				checkboxByText.click();
				System.out.println(sValue);
				break;
				
			}
		}

		//To click the Vital Task checkbox after finding the Minimum Progress
		List<Integer> storeProgressInList= new ArrayList<Integer>();
		
		for(int i=1; i<rowSize; i++)
		{
			
			List<WebElement> rowsList = allrows.get(i).findElements(By.tagName("td")); //get the all columns by using the WebElement list
			WebElement findProgress =  rowsList.get(1); //Get the Progress details using get(1)
			String allProgressName = findProgress.getText().replace("%", "");
			System.out.println(allProgressName);		
			storeProgressInList.add(Integer.parseInt(allProgressName));
			
		}
		System.out.println(storeProgressInList);

		String findMin= Collections.min(storeProgressInList).toString()+"%"; //Collections call contains min() function

		System.out.println(findMin); //FInding the Minimum vale in the list

		String finalXpath = "//*[normalize-space()=\""+findMin+"\"]/following::td[1]/input"; //escape characters \" used in string concat
		System.out.println(finalXpath);
		WebElement clickMinVital = driver.findElement(By.xpath(finalXpath));
		clickMinVital.click();


		driver.quit();

	}

}
