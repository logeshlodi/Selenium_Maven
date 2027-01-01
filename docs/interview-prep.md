# Interview preparation

Questions asked in QA, automation and SDET interviews, grouped by topic. Each section has beginner (B),
intermediate (I) and advanced (A) questions with short answers, an enterprise scenario, common mistakes
and trade-offs. The code that shows each answer is named in brackets. Official docs: https://www.selenium.dev/documentation/

## How to explain this repo in an interview

### Two-minute answer

"This is my Selenium learning repository. It started in 2021 as a Maven quickstart with one `main()` script, and I
modernized it in December 2026. It runs on Java 25, Selenium 4.55.0, JUnit 6.1.3 and AssertJ 3.27.7, built with
the Maven 3.10.3 wrapper, so nobody needs Maven installed. It has 26 numbered topics, from a first script to page objects,
WebDriver BiDi, a Grid in Docker, accessibility scans and visual baselines. Every example is a JUnit test against practice pages that ship
in the repo, served on 127.0.0.1 during the run, so the tests do not depend on a public demo site. Locally I run `./mvnw verify`. In GitHub
Actions the same build runs on Ubuntu and Windows with headless Chrome, the ui tests run again on Firefox and Edge,
and a `selenium/standalone-chrome` container acts as the Grid. It shows that I write tests that can run in parallel,
clean up after themselves and fail with evidence."

### Design choices and why

- **`support/BrowserExtension` and `@BrowserTest` instead of a base test class.** Each test gets its own `WebDriver`
  as a parameter, and the extension always quits it. Trade-off: a JUnit extension is harder for a beginner to read
  than `extends BaseTest`, but tests share no state.
- **Screenshot in `AfterTestExecutionCallback`, quit in `AfterEachCallback`.** The screenshot is taken while the
  browser is still open.
- **`support/PracticeSite` serves `src/test/resources/site/`.** Pages that ship with the tests behave the same
  everywhere. Trade-off: they are simpler than a real application.
- **`Browser` factory reads `-Dbrowser` and `-Dheadless`, and `Settings` lets a system property beat an
  environment variable.** One command can override a CI setting. No URL or key is hard-coded.
- **`junit-platform.properties` enables parallel runs but keeps `same_thread` by default.** Classes opt in with
  `@Execution(CONCURRENT)` (`lesson19_parallel`). Trade-off: safe by default, faster only when asked.
- **Page objects in `lesson17_page_objects/pages` and a `components/NavBar`.** Locators live in one place.

### One problem I solved

- **Situation:** during validation, the double-click test in `lesson05_actions/ActionsTest` failed on Firefox only.
- **Task:** find why one browser behaved differently and fix the cause, not add a retry.
- **Action:** an event log on a debug run showed Firefox moves the pointer in steps, crossed the hover menu above
  the button, opened the submenu, and the double click landed on a menu item. I moved the menu to the end of
  `site/actions.html` and wrote the lesson in a page comment.
- **Result:** the ui tests passed on Firefox and Edge, 75 tests with 0 failures (`docs/modernization-report.md`).

### Follow-up questions to expect

- **Why no `Thread.sleep`?** It always waits the full time and still fails on a slow page. The tests use explicit
  waits (`lesson04_waits/WaitsTest`).
- **How do you stop a missing Grid from failing the build?** `RemoteGridTest` skips with an assumption when no Grid
  address is set, and the CI `remote tests` job fails if that test was skipped there.
- **How do drivers get onto the CI agent?** Selenium Manager finds the browser and downloads the driver. There are
  no driver paths in the code (`support/Browser`).
- **How would you run the suite faster?** `-Djunit.jupiter.execution.parallel.mode.default=concurrent`, which works
  because every test has its own browser.

### If they ask what you would improve

- Allure reports with the screenshot attached to the failed step.
- Network interception and mocking with the WebDriver BiDi `Network` module once it is stable in every browser.
- A cloud Grid example driven only by CI secrets.

## 0. The worked example: a live cricket scoreboard

- **B: Walk me through one test you wrote.** "On a live cricket scoreboard page, I click 'Bowl next ball',
  wait until the overs change instead of sleeping, then check the score, the commentary and the batter's
  runs on the batting card. The locators live in a page object, `ScoreboardPage`, so the test reads in
  cricket terms." (`lesson00_cricket_worked_example/CricketScoreboardTest`)
- **B: Why is the strike rate tested without a browser?** It is a calculation, not something only a
  browser can show. A plain JUnit test checks it in milliseconds, with the same CSV data as the browser
  test. (`StrikeRateTest`)
- **I: How do you read one cell from a table whose columns may change?** Find the row by the batter's
  name and the column by its heading text, then take that index. (`ScoreboardPage.battingCell`)
- **I: What would you test at the edges?** 0 runs off 0 balls (no division by zero), negative runs
  (refused), strike rotation on an odd number of runs and at the end of an over.

## 1. WebDriver basics and setup (topic 1, support)

- **B: What is Selenium WebDriver?** A W3C-standard API to drive a real browser. Each browser has a driver
  (chromedriver, geckodriver, msedgedriver) that receives WebDriver commands over HTTP.
- **B: What is Selenium Manager?** A tool inside Selenium (since 4.6) that finds the installed browser and
  downloads the matching driver. It replaces `System.setProperty("webdriver.chrome.driver", ...)` and WebDriverManager. [`Browser`]
- **B: `close()` versus `quit()`?** `close()` closes the current window; `quit()` closes all windows and ends the session and driver process. [`WindowsTest`]
- **I: Why declare `WebDriver driver` and not `ChromeDriver driver`?** Coding to the interface keeps tests browser independent. [`FirstScriptExample`]
- **I: What are options classes?** `ChromeOptions` and friends: typed capabilities (headless, window size, prefs). They replaced `DesiredCapabilities`. [`Browser`]
- **A: What happens on `new ChromeDriver()`?** Selenium Manager resolves the driver, Selenium starts it as a
  local service, sends a "new session" request with the capabilities, and gets a session id used by every later command.
- **A: What is WebDriver BiDi and how does it differ from CDP?** A W3C two-way protocol over WebSocket: the
  browser sends events (logs, network). CDP is Chrome-only and changes per Chrome version. [`BiDiConsoleTest`]

**Scenario:** tests pass on your laptop and fail on the CI agent with "session not created". Check that the agent
has a browser, that no old driver is on the `PATH`, and that the proxy lets Selenium Manager download; or use a Grid.

**Common mistakes:** hard-coded driver paths; no `quit()` (leaking browsers on CI); `System.exit` in tests.

## 2. Locators (topic 2)

- **B: Name the eight locator strategies.** id, name, className, tagName, linkText, partialLinkText, cssSelector, xpath. [`LocatorsTest`]
- **B: `findElement` versus `findElements`?** The first returns one element or throws `NoSuchElementException`;
  the second returns a list, empty when nothing matches, which is how you assert absence.
- **I: CSS or XPath?** CSS is shorter and usually faster; XPath can match text and walk up the tree
  (`ancestor::`, `following-sibling::`). Prefer id, `data-testid`, then CSS.
- **I: Absolute versus relative XPath?** Absolute (`/html/body/div[2]/...`) breaks when anything above changes; use relative (`//button[text()='Save']`).
- **I: Write an XPath for "the input after the label Email".** `//label[text()='Email']/following-sibling::input[1]`.
- **A: What are relative locators?** Selenium 4 `with(By.tagName("input")).below(By.id("first-name"))`; they
  use element positions on screen, so they depend on layout and window size. [`RelativeLocatorsTest`]
- **A: How do you handle dynamic ids like `btn-48213`?** Match the stable part (`[id^='btn-']`), use another attribute, or ask developers for `data-testid`.

**Common mistakes:** `By.className("btn primary")` (one class only); copying XPath from DevTools; locators spread over tests.

## 3. Element state and assertions (topic 3)

- **B: `isDisplayed`, `isEnabled`, `isSelected`?** Visibility, whether it can be used, whether a check box, radio or option is chosen. [`ElementStateTest`]
- **I: `getDomAttribute` versus `getDomProperty`?** The attribute is the HTML as written; the property is the
  live value (what the user typed). `getAttribute` mixed the two and is deprecated.
- **I: Why does `getText()` return "" for an element I can see in the source?** It returns only visible text; the element is hidden.
- **I: Hard versus soft assertions?** A hard assertion stops at the first failure; soft assertions collect all failures and report them together.
- **A: Why are colours sometimes `rgba(...)` and sometimes `rgb(...)`?** Browsers serialise CSS differently; compare the numbers.

## 4. Waits and synchronisation (topic 4)

- **B: Why not `Thread.sleep`?** It always waits the full time and still fails when the page is slower than the guess.
- **B: Implicit versus explicit wait?** Implicit: every `findElement` retries until the element exists, for the
  whole session. Explicit: wait for a specific condition (visible, clickable, text). [`WaitsTest`]
- **I: Can you mix them?** Selenium advises not to: timeouts can add up unpredictably.
- **I: What is a FluentWait?** An explicit wait where you set timeout, polling interval and exceptions to ignore. `WebDriverWait` is a FluentWait for a driver.
- **I: Write a custom wait condition.** Any lambda `d -> ...` that returns a value when done and null or false while waiting.
- **A: How do you wait for an Angular/React page to settle?** Wait for the element or text the test needs, not for "the framework is idle"; for spinners, wait for invisibility.
- **A: Why does `StaleElementReferenceException` happen and how do you fix it?** The DOM node was replaced
  after you found it. Find it again, keep `By` locators instead of elements, or ignore the exception in the wait. [`DataDrivenLoginTest`]

**Scenario:** 5% of runs fail with `NoSuchElementException` after a click. Replace the sleep after the click with
an explicit wait for the element the next step needs.

## 5. Actions, frames, windows, alerts (topics 5 to 8)

- **B: How do you hover?** `new Actions(driver).moveToElement(menu).perform()`. Forgetting `perform()` does nothing. [`ActionsTest`]
- **B: How do you switch into an iframe?** `driver.switchTo().frame(nameOrIdOrElementOrIndex)`, back with `defaultContent()` or `parentFrame()`. [`FramesTest`]
- **B: How do you handle an alert?** Wait for `alertIsPresent()`, then `accept()`, `dismiss()`, `getText()`, `sendKeys()` for prompts. [`AlertsTest`]
- **I: How do you switch to a new tab?** Remember `getWindowHandle()`, wait for two windows, loop over `getWindowHandles()`, switch to the other. [`WindowsTest`]
- **I: How do you open a new tab in Selenium 4?** `driver.switchTo().newWindow(WindowType.TAB)`.
- **I: Keyboard shortcuts?** `keyDown(Keys.CONTROL).sendKeys("a").keyUp(Keys.CONTROL)` or `Keys.chord(...)`; on macOS use `Keys.COMMAND`.
- **A: Drag and drop doesn't work. Why?** HTML5 drag and drop listens to drag events that WebDriver's mouse
  actions don't produce in every browser. Use `clickAndHold/moveToElement/release` with pauses, or JavaScript that dispatches drag events.
- **A: Nested frames: how do you get from the inner frame to the top?** `defaultContent()`; one level up is `parentFrame()`.

## 6. JavaScript, Shadow DOM, tables, forms (topics 9 to 12)

- **B: When do you use `JavascriptExecutor`?** To read page state, scroll, or set up data; not to click in a user-behaviour test. [`JavaScriptExecutorTest`]
- **I: Why is a JavaScript click risky?** It works on hidden or covered elements, so a test passes where a user would fail.
- **I: How do you reach elements in a shadow root?** `host.getShadowRoot().findElement(By.cssSelector(...))`;
  XPath doesn't work inside; nested components need one `getShadowRoot()` per level. [`ShadowDomTest`]
- **B: How do you choose from a drop-down?** `new Select(element).selectByVisibleText/Value/Index`; only for `<select>`, not custom drop-downs. [`FormsTest`]
- **I: How do you read a table row by its content?** Find the row whose cell matches, then the cell by column index from the header. [`HtmlTable`]
- **A: Date pickers?** Prefer setting the field's ISO value (or typing into the input) over clicking through a calendar widget; test the widget once, separately.

## 7. Files, screenshots, cookies (topics 13 to 15)

- **B: How do you upload a file?** `sendKeys(absolutePath)` on the `<input type="file">`; never click the OS dialog. [`FileUploadDownloadTest`]
- **I: Upload on a Grid?** `((RemoteWebDriver) driver).setFileDetector(new LocalFileDetector())` copies the file to the node. [`RemoteGridTest`]
- **I: How do you verify a download?** Fetch the link with an HTTP client and check status, headers and content; or set the browser's download folder and wait for the file.
- **B: How do you take a screenshot?** `((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE)`; element: `element.getScreenshotAs(...)`. [`ScreenshotsTest`]
- **I: Full-page screenshot?** Firefox has `getFullPageScreenshotAs`; Chrome and Edge through the DevTools command `Page.captureScreenshot` with `captureBeyondViewport`.
- **I: How do you take a screenshot only on failure?** A JUnit extension (`AfterTestExecutionCallback`) or a TestNG listener. [`BrowserExtension`]
- **A: How do you skip the login page in 200 tests?** Log in once through the API, add the session cookie with `driver.manage().addCookie(...)` after opening the domain. [`CookiesTest`]

## 8. Framework design (topics 16, 17, 19, support)

- **B: What is the Page Object Model?** One class per page that owns its locators and offers methods in user language. [`LoginPage`]
- **I: Why return the next page object?** It models navigation (`loginAs` returns `SecureAreaPage`) and enables fluent chains.
- **I: Should page objects contain assertions?** Generally no: they expose state; tests decide what to check.
- **I: What is a page component?** A reusable part (header, menu, table) used by many pages, searching only inside its root element. [`NavBar`]
- **I: PageFactory: why is it discouraged now?** Hidden lazy lookups, no waiting, awkward with components; `By` constants are clearer.
- **I: How do you do data-driven testing?** JUnit `@ParameterizedTest` with `@CsvFileSource` or `@MethodSource`; TestNG `@DataProvider`; Excel with Apache POI in older frameworks. [`DataDrivenLoginTest`]
- **A: How do you make tests safe to run in parallel?** One driver per test (extension or `ThreadLocal`), no static
  state, independent test data, no test order. [`ParallelBrowsersTest`]
- **A: Design a framework for 2,000 UI tests.** Layers: config (env/`-D`), driver factory, page objects and
  components, test data builders, tests tagged by suite; Grid or cloud for parallel runs; reports with screenshots;
  CI stages (smoke on commit, regression nightly); API calls for setup.
- **A: Factory, Singleton, Strategy: where?** Factory: browser creation. Singleton: avoid for WebDriver (breaks parallel runs); acceptable for read-only config. Strategy: interchangeable login or data sources.

## 9. Grid, CI and cloud (topic 20)

- **B: What is Selenium Grid?** A hub that routes sessions to nodes running browsers. [`docker-compose.yml`]
- **I: How does a test connect?** `new RemoteWebDriver(gridUrl, options)`. [`RemoteGridTest`]
- **I: How do you run on BrowserStack or Sauce Labs?** Their hub URL plus vendor options (`"bstack:options"`), keys from CI secrets.
- **I: Headless in CI: any catch?** Set a window size; some layouts differ from a real screen.
- **A: Why is the Grid test skipped locally instead of failing?** An assumption: a missing environment is not a product bug, and the build stays green on laptops.
- **A: How do you run Selenium tests in Jenkins/GitHub Actions/Azure?** `./mvnw -B verify`, publish `target/surefire-reports`, upload screenshots, cache `~/.m2`; Grid as a service container.

## 10. UI and UX quality (topics 21 to 24)

- **B: How do you test accessibility with Selenium?** Inject axe-core and run it in the page; fail on WCAG A and AA violations. [`Axe`, `AccessibilityTest`]
- **I: What can an automated scan not find?** Whether Tab order makes sense, whether focus is visible, whether an error takes you to the field and says why. Test those with the keyboard. [`AccessibilityTest#keyboardOrder`]
- **I: How do you test a responsive page?** Resize the window, read `window.innerWidth`, and check numbers: page scroll width, column count from element rectangles, tap targets of at least 44 px. [`ResponsiveLayoutTest`]
- **I: Window size or mobile emulation?** Window size works in every browser and tests the CSS breakpoints; Chrome's mobile emulation adds touch, pixel ratio and a phone user agent.
- **A: How do you keep visual tests from being flaky?** Element screenshots, mask dynamic parts, a colour tolerance and an allowed share of pixels, baselines per browser and system, a diff picture on failure. [`VisualBaseline`]
- **I: How do you test the offline path?** `HasNetworkConditions` with `offline=true` (Chrome, Edge), then check the page's message. [`BrowserFeaturesTest`]
- **A: How do you test a passkey sign-up?** A virtual authenticator (`HasVirtualAuthenticator`) answers WebAuthn; open the page by host name, since WebAuthn refuses IP addresses.

## Frequently asked comparisons

| Question | Short answer |
| --- | --- |
| Selenium vs Playwright | Selenium: W3C standard, every language and browser, huge ecosystem, Grid. Playwright: auto-waiting, tracing, network mocking built in, bundled browsers. |
| JUnit vs TestNG | Both fine. JUnit: extensions, modern parameterized tests. TestNG: `@DataProvider`, groups, XML suites, listeners familiar to many teams. |
| Implicit vs explicit wait | Explicit, always; implicit only in old code, never mixed. |
| CSS vs XPath | CSS by default; XPath for text and walking up. |
| Hard vs soft assertions | Hard for preconditions; soft for many independent checks on one page. |

## Best-practice checklist to quote

- Selenium Manager, options classes, `--headless=new`.
- Explicit waits; no sleeps; no mixed waits.
- Stable locators (id, `data-testid`); no absolute XPath.
- Page objects without assertions; components for shared parts.
- One browser per test; always quit; screenshot on failure.
- Configuration and secrets from the environment.
- Tests independent and parallel-safe; tags for smoke and regression.
- UI tests for journeys; set up data through APIs.
- Accessibility, responsive and visual checks in the same suite, not after release.
