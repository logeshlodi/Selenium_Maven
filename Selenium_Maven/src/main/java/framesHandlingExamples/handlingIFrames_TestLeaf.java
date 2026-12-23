package framesHandlingExamples;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;



public class handlingIFrames_TestLeaf {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		//Configured the Chrome driver in Environment Variable so not call System.setProperty
		WebDriver driver = new ChromeDriver();
		
		
		// Maximize browser
		driver.manage().window().maximize();

		// Navigate to URL
		driver.get("http://www.leafground.com/pages/frame.html");
		
		//Switching to single frame
		driver.switchTo().frame(0); //Switching to first frame using frame(0) if Id or Name is not available lets go with index and it starts from zero
		
		WebElement clickCheckboxinFirstFrame = driver.findElement(By.id("Click"));
		clickCheckboxinFirstFrame.click();
		
		String firstClickText = clickCheckboxinFirstFrame.getText();
		System.out.println(firstClickText);
		
		driver.switchTo().parentFrame(); //Come out from the frame. ParentFrame() moves one step backward not fully
		
		
		//Switching to Nested Frames
		driver.switchTo().frame(1).switchTo().frame("frame2");
		
		WebElement clickCheckboxinNestedFrame = driver.findElement(By.id("Click1"));
		clickCheckboxinNestedFrame.click();
		String secondClickText = clickCheckboxinNestedFrame.getText();
		System.out.println(secondClickText);
		
		driver.switchTo().defaultContent(); //defaultContent() will entirely comes back, if multiple frames we already switched in
		
		//To find all Frames count
		List<WebElement> totalFrames = driver.findElements(By.tagName("iframe")); 
		int allFrames = totalFrames.size();
		System.out.println("No of Frames : "+allFrames);
		
		driver.quit();
		

	}

}
