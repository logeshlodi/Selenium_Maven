# Selenium cheat sheet

One page of the commands and code this repository uses. On Windows use `mvnw.cmd` instead of `./mvnw`.
New words are in the [glossary](learning/glossary.md).

## Commands

```bash
./mvnw verify                                   # everything: compile, every test, reports
./mvnw test -Psmoke                             # the smoke tests only
./mvnw verify -Pno-browser                      # only the tests that need no browser
./mvnw test -Dtest=WaitsTest                    # one class
./mvnw test -Dtest=WaitsTest#fluentWait         # one method
./mvnw test -Dtest='io.github.logeshlodi.selenium.lesson04_waits.**'   # one topic
./mvnw test -Dtest='%regex[.*lesson0[1-4]_.*]'  # a range of topics (step 1 of the learning order)
./mvnw test -Dheadless=false                    # watch the browser
./mvnw test -Dbrowser=firefox                   # or edge
./mvnw test -Dsurefire.rerunFailingTestsCount=2 # re-run a failed test up to twice
./mvnw test -Djunit.jupiter.execution.parallel.mode.default=concurrent   # in parallel
./mvnw -q test-compile exec:java -Dheadless=false                          # the first script as a program
docker compose up -d && SELENIUM_REMOTE_URL=http://localhost:4444 ./mvnw test -Dgroups=remote   # on a Grid
./mvnw verify surefire-report:report-only       # HTML report in target/reports/surefire.html
```

## Start and stop

```java
WebDriver driver = new ChromeDriver();           // Selenium Manager finds the driver
driver.get("https://example.com");
driver.getTitle(); driver.getCurrentUrl(); driver.getPageSource();
driver.quit();                                   // always, in finally (or use @BrowserTest)
```

## Locators (in order of preference)

```java
By.id("score")
By.cssSelector("[data-testid='score']")
By.name("username")
By.cssSelector("#batting tbody tr")
By.linkText("Sign out")
By.xpath("//tr[td[1]='Rohan Iyer']/td[3]")       // the runs of one batter
RelativeLocator.with(By.tagName("input")).below(By.id("label"))
```

## Elements

```java
WebElement e = driver.findElement(locator);      // throws if missing
List<WebElement> all = driver.findElements(locator);   // empty list if missing
e.click(); e.sendKeys("text"); e.clear(); e.submit();
e.getText(); e.getDomProperty("value"); e.getDomAttribute("id");
e.isDisplayed(); e.isEnabled(); e.isSelected();
```

## Waits

```java
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
wait.until(ExpectedConditions.elementToBeClickable(locator));
wait.until(ExpectedConditions.textToBe(locator, "(32.1 ov)"));
wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
wait.until(ExpectedConditions.alertIsPresent());
// Never: Thread.sleep(2000);
```

## Switching

```java
driver.switchTo().frame("name");  driver.switchTo().parentFrame();  driver.switchTo().defaultContent();
driver.switchTo().window(handle); driver.getWindowHandles(); driver.switchTo().newWindow(WindowType.TAB);
Alert a = driver.switchTo().alert(); a.getText(); a.accept(); a.dismiss(); a.sendKeys("text");
SearchContext shadow = host.getShadowRoot(); shadow.findElement(By.cssSelector("button"));
```

## Forms, actions, JavaScript

```java
new Select(element).selectByVisibleText("Mumbai Mavericks");   // also ByValue, ByIndex
fileInput.sendKeys(path.toAbsolutePath().toString());          // upload
new Actions(driver).moveToElement(menu).click(item).perform(); // hover, then click
new Actions(driver).dragAndDrop(from, to).perform();
((JavascriptExecutor) driver).executeScript("return document.title;");
```

## Screenshots and cookies

```java
byte[] page = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
byte[] one = element.getScreenshotAs(OutputType.BYTES);
driver.manage().addCookie(new Cookie("session", "abc"));       // open a page of the site first
driver.manage().getCookieNamed("session"); driver.manage().deleteAllCookies();
```

## JUnit and AssertJ

```java
@Test @Tag("smoke") @DisplayName("shows the score")
@ParameterizedTest @CsvFileSource(resources = "/data/cricket-batters.csv", numLinesToSkip = 1)
@BeforeEach void open(WebDriver driver, PracticeSite site) { ... }   // this repo's @BrowserTest fills both
assertThat(score).isEqualTo("CHE 182/3");
assertThat(squad).hasSize(5).contains("Sanjay Pillai");
SoftAssertions.assertSoftly(soft -> { soft.assertThat(a).isTrue(); soft.assertThat(b).isFalse(); });
```

## Where things are

| Looking for | Path |
| --- | --- |
| Practice pages | `src/test/resources/site/` (list: `index.html`) |
| Test data | `src/test/resources/data/` |
| Browser start-up and settings | `src/test/java/io/github/logeshlodi/selenium/support/` |
| Reports | `target/surefire-reports/`, `target/reports/surefire.html` |
| Screenshots of failed tests | `target/screenshots/` |
