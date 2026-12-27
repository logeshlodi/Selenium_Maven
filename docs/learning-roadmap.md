# Learning roadmap

Work through the topics in order. For each one: read the package's Javadoc, read the test, run it
with the browser visible (`-Dheadless=false`), then change something and watch it fail. The practice
page for every topic is in `src/test/resources/site`; open `index.html` from a running test or read the HTML.

Run one topic: `./mvnw test -Dtest='com.lodi.selenium.t05_actions.**' -Dheadless=false`.

## Stage 1: first steps (day 1)

| # | Topic | You can answer |
| --- | --- | --- |
| 1 | First script (`FirstScript`, then `FirstScriptTest`) | What does Selenium Manager do? Why `quit()` in `finally`? Why a test instead of `println("Passed")`? |
| 2 | Locators | Which locator do you choose first, and why not absolute XPath? What does `findElements` return when nothing matches? |
| 3 | Element state | What is the difference between an attribute and a property? Why soft assertions? |
| 4 | Waits | Why not `Thread.sleep`? Explicit versus implicit versus fluent waits. |

## Stage 2: interactions (day 2)

| # | Topic | You can answer |
| --- | --- | --- |
| 5 | Actions | What does `perform()` do? How is drag and drop built from smaller steps? |
| 6 | Frames | Why is an element in an iframe "not found"? `parentFrame` versus `defaultContent`. |
| 7 | Windows | What is a window handle? `close()` versus `quit()`. |
| 8 | Alerts | What happens to other commands while an alert is open? |
| 9 | JavaScript | When is a JavaScript click a bad idea? What type does a JavaScript number come back as? |
| 10 | Shadow DOM | Why do normal locators miss shadow content? Which locators work inside a shadow root? |

## Stage 3: real pages (day 3)

| # | Topic | You can answer |
| --- | --- | --- |
| 11 | Tables | How do you find a row by its content, and why by column name? |
| 12 | Forms | How does `Select` work? Why are date fields hard? |
| 13 | Files | How do you upload without the OS dialog? Two ways to check a download. |
| 14 | Screenshots | Element versus full-page screenshots; when does the framework take one by itself? |
| 15 | Cookies | How can a cookie skip the login page in every test? |

## Stage 4: framework skills (days 4 and 5)

| # | Topic | You can answer |
| --- | --- | --- |
| 16 | Data-driven | `@CsvFileSource` versus `@MethodSource`; where do real passwords go? |
| 17 | Page objects | Why page objects return the next page; what a page component is; PageFactory's drawbacks. |
| 18 | BiDi | What does BiDi add over classic WebDriver? How do you fail a test on a JavaScript error? |
| 19 | Parallel | What must be true before tests can run in parallel? |
| 20 | Grid | Hub and nodes; why the test is skipped without `SELENIUM_REMOTE_URL`; what a cloud Grid needs. |

Then read `support/`: the browser factory, the settings order, and the extension that ties it together.
That is a complete, small enterprise framework. Compare it with a "BaseTest" class you may have used.

## More ways: your earlier examples

The `classic` package holds 83 earlier `main()` programs (from the laptop copy), updated for Selenium 4 and
Java 25. They do the same topics another way, and many are interview questions ("different ways to
refresh", "enter text without sendKeys"). After a topic's test, run its classic programs and compare.
They open local copies of the practice sites they were written for (the live sites with
`-Dclassic.live=true`), check their result, and CI runs every one of them. Every program, with what
changed and how CI runs it: [CLASSIC-EXAMPLES.md](CLASSIC-EXAMPLES.md).

| # | Topic | Classic programs (package `com.lodi.selenium.classic`) |
| --- | --- | --- |
| 1 | First script, browser options | `differentWays_Maximize`, `differentWays_Refresh`, `desiredCapabilitiesExamples` (incognito in Chrome, Edge, Firefox, Opera; attach to a running Chrome), `handleUntrustedSSL_*`, extension examples |
| 2 | Locators | `GetGoogleSuggestions`, `SearchResultLinks`, `activeElementExamples`, `NoSuchElementExample`, `hyperLinkExamples` |
| 3 | Element state | `buttonExamples`, `editFieldsExamples`, `checkBoxExample`, `TextUnderlinedOrNot`, `tooltipExample_usingTitleAttribute`, exception examples |
| 4 | Waits | `waitConceptExamples` (4 explicit waits, 3 fluent waits, implicit wait), `StaleElementReferenceExample` |
| 5 | Actions | `dragAndDropExamples` (7 programs), `robotClassExamples.RobotMouseEvent`, `differentWays_GoogleSearch`, `tooltipExample_usingActionClass` |
| 6 | Frames | `handlingIFrames_LetCode`, `handlingIFrames_TestLeaf`, `NoSuchFrameExceptionExample` |
| 7 | Windows | `windowHandling_letCode`, `windowHandling_LearnAutomation`, `UST_AutomationQuestion` |
| 8 | Alerts | `alertExamples`, `ExplicitWait_alertIsPresent`, `RightClick`, `UnhandledAlertExample` |
| 9 | JavaScript | `scrollDownExamples`, `scrollDownExamples_usingRobot`, `HighLight`, `PrintTitle`, `inputWithoutSendKeysExample`, `handleSSLExamples` (Safari), `clipBoardCopyPasteExamples` |
| 11 | Tables | `dynamicTable_TestLeaf`, `dynamicTable_letCode`, `ItemsPrice` |
| 12 | Forms | `handleDropDown_TestLeaf`, `handleDropDown_letCode`, `calendarExamples` (4 date pickers), `radioButtonExampes`, `autoCompletionExamples` |
| 13 | Files | `fileDownloadExamples`, `fileUploadExamples` (Robot and the OS dialog), `zipFileExamples` |
| 14 | Screenshots | `takesScreenShotExamples` (window, element, cropped element, AShot full page, Robot with an alert), `SeleniumScreenShot` |
| 15 | Cookies | `ReadCookieDetails` then `useStoredCookie` (save a session to a file and reuse it) |
| 17 | Page objects | `activeElementExamples` (PageFactory) |
| 19, 20 | Parallel, Grid | `NoSuchSessionExceptionExample`, `UnreachableBrowserExample` |

## Selenium 3 to Selenium 4

| Selenium 3 habit | Selenium 4 way | Topic |
| --- | --- | --- |
| `System.setProperty("webdriver.chrome.driver", path)` or WebDriverManager | Selenium Manager, nothing to set | 1 |
| `DesiredCapabilities` | `ChromeOptions`, `FirefoxOptions`, `EdgeOptions` | 1, 20 |
| `getAttribute` | `getDomAttribute` / `getDomProperty` | 3 |
| `new WebDriverWait(driver, 10)` (seconds as a number) | `new WebDriverWait(driver, Duration.ofSeconds(10))` | 4 |
| `implicitlyWait(10, TimeUnit.SECONDS)` | `implicitlyWait(Duration.ofSeconds(10))` | 4 |
| JavaScript or Robot to open a tab | `driver.switchTo().newWindow(WindowType.TAB)` | 7 |
| JavaScript to reach a shadow root | `element.getShadowRoot()` | 10 |
| AShot for element screenshots | `element.getScreenshotAs(...)` (AShot kept in `classic.takesScreenShotExamples` for comparison) | 14 |
| Chrome DevTools (CDP) for logs | WebDriver BiDi (`LogInspector`) | 18 |
| `--headless` | `--headless=new` (Chrome and Edge) | support |
| Selenium Grid 3 hub and node jars | Grid 4 in Docker (`selenium/hub`, `selenium/node-*`) | 20 |
| Relative positions by hand | Relative locators: `with(By.tagName("input")).below(...)` | 2 |

## What to learn next

- **JUnit in depth**: the `JUnit_Maven` repository (extensions, suites, lifecycle).
- **TestNG**: the `TestNG_Maven` repository, the other common runner in Selenium frameworks.
- **API testing**: REST Assured, so UI tests can set up data through the API.
- **Reporting**: Allure or ExtentReports.
- **Playwright**: a newer browser tool worth comparing (auto-waiting, tracing).
- **Cloud Grids**: BrowserStack, Sauce Labs or LambdaTest, with keys from CI secrets.

## Official documentation

- Selenium: https://www.selenium.dev/documentation/
- Selenium Manager: https://www.selenium.dev/documentation/selenium_manager/
- WebDriver BiDi: https://www.selenium.dev/documentation/webdriver/bidi/
- Selenium Grid: https://www.selenium.dev/documentation/grid/
- JUnit: https://docs.junit.org/current/user-guide/
- AssertJ: https://assertj.github.io/doc/
