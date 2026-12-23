package advanceSeleniumExamples;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Base64;

import org.openqa.selenium.io.Zip;

public class zipFileExamples {

	public static void main(String[] args) throws FileNotFoundException, IOException {
		// TODO Auto-generated method stub
		
		
		//Unzip the Folder
		Zip.unzip(new FileInputStream("Books.zip"), new File("./Books"));
		
		
		//Zip the Folder
		/*
		 * String zip = Zip.zip(new File("./Books"));
		 * 
		 * BufferedOutputStream stream = new BufferedOutputStream(new
		 * FileOutputStream("./Books.zip") , 10000 );
		 * 
		 * byte[] decode = Base64.getDecoder().decode(zip);
		 * 
		 * stream.write(decode); stream.close();
		 */

	}

}
