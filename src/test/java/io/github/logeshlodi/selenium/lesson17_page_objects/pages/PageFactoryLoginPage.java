package io.github.logeshlodi.selenium.lesson17_page_objects.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

/**
 * The same login page written with {@link PageFactory} and {@code @FindBy}, the style many
 * older frameworks and interview questions use.
 *
 * <p>{@code PageFactory.initElements} fills the fields with proxies that look the element up
 * on every use. It works, but the Selenium team does not recommend it any more: the fields hide
 * when lookups happen, they cannot wait, and they don't fit components or lists well. The
 * {@code By} constants in {@link LoginPage} are the recommended style.
 */
public final class PageFactoryLoginPage {

    @FindBy(id = "username")
    private WebElement username;

    @FindBy(id = "password")
    private WebElement password;

    @FindBy(css = "[data-testid='login-button']")
    private WebElement submit;

    @FindBy(id = "flash")
    private WebElement flash;

    public PageFactoryLoginPage(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    public PageFactoryLoginPage loginExpectingError(String user, String pass) {
        username.sendKeys(user);
        password.sendKeys(pass);
        submit.click();
        return this;
    }

    public String message() {
        return flash.getText();
    }
}
