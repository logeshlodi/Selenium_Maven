package com.lodi.selenium.classic.InterviewQuestions;

import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Interview question: get the page title without {@code getTitle()}, through JavaScript.
 * Topic 9 (JavaScript executor).
 *
 * <p>Added: {@code quit()} in {@code finally}, so the browser does not stay open.
 */
public class PrintTitle {

    public static void main(String[] args) {
        ChromeDriver driver = new ChromeDriver();
        try {
            driver.get("https://letcode.in/");
            Object title = driver.executeScript("return document.title");
            System.out.println(title);
            System.out.println("Same as getTitle(): " + driver.getTitle().equals(title));
        } finally {
            driver.quit();
        }
    }
}
