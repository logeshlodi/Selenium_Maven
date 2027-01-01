package io.github.logeshlodi.selenium.lesson00_cricket_worked_example;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page object for the live scoreboard: tests ask for "the score" or "bowl the next ball", and only
 * this class knows the locators. If the page's HTML changes, this class changes and the tests do not.
 * It holds no assertions: the tests decide what to check.
 */
public class ScoreboardPage {

    private static final By SCORE = By.cssSelector("[data-testid='score']");
    private static final By OVERS = By.cssSelector("[data-testid='overs']");
    private static final By NEED = By.cssSelector("[data-testid='need']");
    private static final By BOWL = By.id("bowl");
    private static final By BALL_IN_PROGRESS = By.id("status");
    private static final By BATTING_HEADERS = By.cssSelector("#batting thead th");
    private static final By BATTING_ROWS = By.cssSelector("#batting tbody tr");
    private static final By LATEST_COMMENTARY = By.cssSelector("#commentary li:first-child");
    private static final By TEAM = By.id("team");
    private static final By SQUAD = By.cssSelector("#squad li");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public ScoreboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    public ScoreboardPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(SCORE));
        return this;
    }

    public String score() {
        return driver.findElement(SCORE).getText();
    }

    public String overs() {
        return driver.findElement(OVERS).getText();
    }

    public String need() {
        return driver.findElement(NEED).getText();
    }

    /**
     * Bowls one ball and waits until the page has shown it. The page takes a moment, like a real
     * score app; the wait checks every half second instead of sleeping for a guessed time.
     */
    public ScoreboardPage bowlNextBall() {
        String oversBefore = overs();
        driver.findElement(BOWL).click();
        wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(OVERS, oversBefore)));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(BALL_IN_PROGRESS));
        return this;
    }

    public String latestCommentary() {
        return driver.findElement(LATEST_COMMENTARY).getText();
    }

    /**
     * One cell of the batting card, found by the batter's name and the column's heading, so the
     * test still works if a column is added or the rows change order.
     */
    public String battingCell(String batter, String column) {
        List<String> headers = driver.findElements(BATTING_HEADERS).stream().map(WebElement::getText).toList();
        int index = headers.indexOf(column);
        if (index < 0) {
            throw new IllegalArgumentException("No column '" + column + "' in " + headers);
        }
        return driver.findElements(BATTING_ROWS).stream()
                .map(row -> row.findElements(By.tagName("td")))
                .filter(cells -> cells.get(0).getText().equals(batter))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No batter '" + batter + "' on the card"))
                .get(index)
                .getText();
    }

    public List<String> squadOf(String team) {
        new Select(driver.findElement(TEAM)).selectByVisibleText(team);
        return driver.findElements(SQUAD).stream().map(WebElement::getText).toList();
    }
}
