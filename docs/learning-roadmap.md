# Learning roadmap

Work through the topics in order. For each one: read the package's Javadoc, read the test, run it
with the browser visible (`-Dheadless=false`), then change something and watch it fail. The practice
page for every topic is in `src/test/resources/site`; open `index.html` from a running test or read the HTML.

Run one topic: `./mvnw test -Dtest='io.github.logeshlodi.selenium.lesson05_actions.**' -Dheadless=false`.

Brand new to testing? Do the [beginner kit](learning/start-here.md) first: [chapter 0](learning/00-start-from-zero.md)
and the [cricket scoreboard worked example](learning/worked-example-cricket.md) (`lesson00_cricket_worked_example`).
Each stage below has a plain-English chapter in [docs/learning](learning/README.md).

## Stage 1: first steps (day 1)

| # | Topic | You can answer |
| --- | --- | --- |
| 1 | First script (`FirstScriptExample`, then `FirstScriptTest`) | What does Selenium Manager do? Why `quit()` in `finally`? Why a test instead of `println("Passed")`? |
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

## Stage 5: UI and UX quality (day 6)

| # | Topic | You can answer |
| --- | --- | --- |
| 21 | Accessibility | What does an axe scan find, and what can it not find? Why test Tab order and focus by hand? What is `aria-describedby` for? |
| 22 | Responsive layout | Why check `innerWidth` after `setSize`? How do you test "no sideways scrolling" and column counts without screenshots? Window size versus mobile emulation. |
| 23 | Visual checks | Why compare an element and not the page? How do you stop a clock or an advert from failing the check? Why one baseline folder per browser and system? |
| 24 | Browser features | How do you check that a page prints? How do you test the offline path? What does a virtual authenticator replace? |
| 25 | XPath and CSS in depth | How do you find a button in the row that holds some text? What does `(//a)[2]` mean next to `//a[2]`? How do you locate an element whose id changes on every load? |
| 26 | More controls | Why can `Select` not drive a React drop-down? How do you read every row of a table in pages? Which browser questions can Selenium not click, and how do you answer them before they are asked? |
| 27 | Network and console checks (BiDi) | How do you mock an API answer and test the error path? Why do BiDi events need thread-safe lists and waits? How do you fail every UI test on a JavaScript error? See [bidi-network-console.md](bidi-network-console.md). |

Where the ideas for topics 21 to 24 came from (each written fresh for this repository, nothing copied):
[SeleniumBase](https://github.com/seleniumbase/SeleniumBase) (MIT) for accessibility, visual and
mobile checks, [Selenium's own repository and docs](https://github.com/SeleniumHQ/selenium)
(Apache 2.0) for printing, network conditions and the virtual authenticator, and
[WebDriverManager's examples](https://github.com/bonigarcia/webdrivermanager-examples) (Apache 2.0)
for window sizes and headless runs. The accessibility rules are [axe-core](https://github.com/dequelabs/axe-core) (MPL 2.0).

Then read `support/`: the browser factory, the settings order, and the extension that ties it together.
That is a complete, small enterprise framework. Compare it with a "BaseTest" class you may have used.

## More ways: your earlier examples

The `classic` package holds 98 `main()` programs (83 from the laptop copy, one flow restored from the old version, 14
added in December 2026 for the controls they did not cover), updated for Selenium 4 and
Java 25. They do the same topics another way, and many are interview questions ("different ways to
refresh", "enter text without sendKeys"). After a topic's test, run its classic programs and compare.
They open local copies of the practice sites they were written for (the live sites with
`-Dclassic.live=true`), check their result, and CI runs every one of them. Every program, with what
changed and how CI runs it: [classic-examples.md](classic-examples.md).

| # | Topic | Classic programs (package `io.github.logeshlodi.selenium.classic`) |
| --- | --- | --- |
| 1 | First script, browser options | `WaysToMaximizeExample`, `WaysToRefreshExample`, `capabilities` (incognito in Chrome, Edge, Firefox, Opera; attach to a running Chrome), `UntrustedCertificate*Example`, extension examples |
| 2 | Locators | `SearchSuggestionsExample`, `SearchResultLinksExample`, `ActiveElementExample`, `NoSuchElementExample`, `HyperlinkExample` |
| 3 | Element state | `ButtonExample`, `TextFieldExample`, `CheckBoxExample`, `TextUnderlinedExample`, `TooltipTitleAttributeExample`, exception examples |
| 4 | Waits | `waits` (4 explicit waits, 3 fluent waits, implicit wait, `DisappearingElementsExample`), `StaleElementReferenceExample` |
| 5 | Actions | `actions` (9 programs, with `DoubleClickExample` and `KeyPressesExample`), `robot.RobotMouseClickExample`, `WaysToPressEnterExample`, `TooltipHoverExample`, `SliderExample` |
| 6 | Frames | `NestedFramesExample`, `FramesByIndexExample`, `NoSuchFrameExample` |
| 7 | Windows | `SwitchWindowsByIndexExample`, `CloseChildWindowsExample`, `SwitchToNewWindowExample` |
| 8 | Alerts | `AlertExample`, `ExplicitWaitAlertIsPresentExample`, `RightClickExample`, `UnhandledAlertExample` |
| 9 | JavaScript | `ScrollWithJavaScriptExample`, `RobotScrollExample`, `HighlightElementExample`, `PrintTitleExample`, `InputWithoutSendKeysExample`, `SafariCertificateWarningExample` (Safari), `ClipboardCopyPasteExample`, `InfiniteScrollExample`, `BrokenLinksImagesExample` |
| 10 | Shadow DOM | `shadowdom.ShadowRootExample` |
| 11 | Tables | `WebTableExample`, `TableRowCheckboxExample`, `ItemsPriceTotalExample`, `SortableTableExample`, `PaginatedTableExample` |
| 12 | Forms | `SelectDropDownExample`, `CustomDropDownExample`, `calendars` (4 date pickers), `RadioButtonExample`, `AutoCompleteExample`, `TextAreaExample`, `ReactSelectExample`, `SliderExample` |
| 13 | Files | `FileDownloadExample`, `FileUploadRobotExample` (Robot and the OS dialog), `ZipFileExample` |
| 14 | Screenshots | `screenshots` (window, element, cropped element, AShot full page, Robot with an alert), `TimestampedScreenshotExample` |
| 15 | Cookies | `SaveCookiesExample` then `UseStoredCookiesExample` (save a session to a file and reuse it), `WebStorageExample` (local and session storage) |
| 26 | More controls | `GeolocationExample`, `NotificationsExample`, and the programs above for each control |
| 17 | Page objects | `ActiveElementExample` (PageFactory) |
| 19, 20 | Parallel, Grid | `NoSuchSessionExample`, `UnreachableBrowserExample` |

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
| AShot for element screenshots | `element.getScreenshotAs(...)` (AShot kept in `classic.screenshots` for comparison) | 14 |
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
- **AI assistants**: [selenium-mcp.md](selenium-mcp.md), Selenium as a tool for an assistant.
- **Cloud Grids**: BrowserStack, Sauce Labs or LambdaTest, with keys from CI secrets.

## Official documentation

- Selenium: https://www.selenium.dev/documentation/
- Selenium Manager: https://www.selenium.dev/documentation/selenium_manager/
- WebDriver BiDi: https://www.selenium.dev/documentation/webdriver/bidi/
- Selenium Grid: https://www.selenium.dev/documentation/grid/
- JUnit: https://docs.junit.org/current/user-guide/
- AssertJ: https://assertj.github.io/doc/
