# Classic examples: more ways to do each topic

In December 2026 the laptop copy of this repository still held 83 `main()` programs that had never
been committed (pushed to the `laptop-files` branch first, in the old `Selenium_Maven/src/main/java`
folder). They are now part of the learning path, in
`src/test/java/com/lodi/selenium/classic/<package>/`, with their package and class names kept.

They are a **second way** next to the numbered topics: the topic packages (`t01` to `t20`) are
JUnit tests against the local practice site, while these are plain programs against live public
practice sites (LetCode, LeafGround, demoqa, jQuery UI, Guru99 and others), the way they were
first written. Many are interview questions, and many show **different ways** to do one thing
(`differentWays_*`, two date pickers, two tooltips, three fluent waits, two table pages...).

## What changed so they compile with Selenium 4.55 and Java 25

- No `System.setProperty("webdriver.chrome.driver", "D:\\...")`: Selenium Manager finds the driver.
- `Thread.sleep` replaced by explicit waits wherever the program waited for the page. Robot programs
  use Robot's own `delay`; `HighLight` keeps its 250 ms pauses because they are the flashing effect.
- `quit()` in `finally`, so a failed step does not leave a browser open.
- `getAttribute` became `getDomAttribute` or `getDomProperty`; `OperaDriver` (removed) became
  `ChromeOptions` with Opera's binary; Guava's `Function` and `Predicate` became
  `java.util.function.Function`; `new Boolean(...)` became `Boolean.parseBoolean`.
- Files go to `target/classic/` (screenshots, downloads, saved cookies, zip work) instead of
  `D:\Java Workplace\...`, `C:\Users\...\Downloads` or the project folder, so run output is never committed.
- Typed e-mail addresses and names are example values (`learner@example.com`). Demo logins that a
  practice site publishes for everyone (Guru99, PHPTravels, the-internet) are kept.
- A few bugs were fixed on the way; each class's Javadoc says what (for example, options that were
  built but never passed to the driver, cookies added before the site was open, a fluent wait that
  was commented out because it did not compile).

Every class starts with a Javadoc that says what it teaches and how it differs from the tested
version of the same topic.

## How to run one

They compile with every build but never run in CI: they have no `@Test` methods, and public sites
change, add bot checks or go offline. Run one with the browser visible:

```
./mvnw -q test-compile exec:java -Dexec.mainClass=com.lodi.selenium.classic.waitConceptExamples.ImplicitWait
./mvnw -q test-compile exec:java -Dexec.mainClass=com.lodi.selenium.classic.InterviewQuestions.differentWays_GoogleSearch -Dexec.args=3
```

On Windows use `mvnw.cmd`. If a site has changed its HTML, the program fails at that step: compare
with the tested topic, which uses the local practice pages.

### Files that are not in the repository

| Program | Needs | Pass it with |
| --- | --- | --- |
| `advanceSeleniumExamples.AutomateWeatherApp` | a weather Chrome extension (`.crx`) | `-Dextension.weather=<path>` |
| `advanceSeleniumExamples.ChromeExtDictionary` | a dictionary Chrome extension (`.crx`) | `-Dextension.dictionary=<path>` |
| `advanceSeleniumExamples.httpWindowAuthenicationExamples` | optional: a basic-auth Chrome extension (`.crx`); without it Selenium 4's `HasAuthentication` is used | `-Dextension.basicauth=<path>` |
| `desiredCapabilitiesExamples.operaIncognitoExamples` | Opera installed | `-Dopera.binary=<path to opera.exe>` |
| `advanceSeleniumExamples.zipFileExamples` | optional: your own `.zip` to unzip | `-Dzip.file=<path>` |
| `advanceSeleniumExamples.fileUploadExamples` | optional: the file to upload | `-Dupload.file=<path>` |
| `cookiesExamples.useStoredCookie` | the file `ReadCookieDetails` writes | run `ReadCookieDetails` first |

Chrome extensions are other people's software, so they are not committed. Download the extension
from the Chrome Web Store with a `.crx` downloader, or pack an installed one (`chrome://extensions`,
Developer mode, "Pack extension"), keep it outside the repository (`*.crx` is ignored by git) and pass
its path. Without the file, the program prints what it needs and stops.

## By topic

Each topic's tested version first, then the classic programs that show another way.

| # | Tested version | Classic programs |
| --- | --- | --- |
| 1 | `t01_first_script` | `InterviewQuestions.differentWays_Maximize`, `InterviewQuestions.differentWays_Refresh`, `advanceSeleniumExamples.AutomateWeatherApp`, `advanceSeleniumExamples.ChromeExtDictionary`, `advanceSeleniumExamples.handleUntrustedSSL_Chrome`, `advanceSeleniumExamples.handleUntrustedSSL_Edge`, `advanceSeleniumExamples.handleUntrustedSSL_Firefox`, `advanceSeleniumExamples.httpWindowAuthenicationExamples`, `desiredCapabilitiesExamples.chromeIncognitoExamples`, `desiredCapabilitiesExamples.edgeIncognitoExamples`, `desiredCapabilitiesExamples.firefoxIncognitoExamples`, `desiredCapabilitiesExamples.operaIncognitoExamples`, `desiredCapabilitiesExamples.runInExistingBrowserExamples`, `seleniumExceptionsExamples.NoSuchSessionExceptionExample` |
| 2 | `t02_locators` | `InterviewQuestions.GetGoogleSuggestions`, `InterviewQuestions.SearchResultLinks`, `InterviewQuestions.activeElementExamples`, `seleniumExceptionsExamples.NoSuchElementExample`, `seleniumWebElementExamples.hyperLinkExamples` |
| 3 | `t03_elements` | `InterviewQuestions.TextUnderlinedOrNot`, `desiredCapabilitiesExamples.runInExistingBrowserExamples`, `seleniumExceptionsExamples.ElementNotVisibleExample`, `seleniumExceptionsExamples.InvalidElementStateExample`, `seleniumExceptionsExamples.StaleElementReferenceExample`, `seleniumWebElementExamples.buttonExamples`, `seleniumWebElementExamples.checkBoxExample`, `seleniumWebElementExamples.editFieldsExamples`, `seleniumWebElementExamples.hyperLinkExamples`, `seleniumWebElementExamples.tooltipExample_usingTitleAttribute` |
| 4 | `t04_waits` | `InterviewQuestions.GetGoogleSuggestions`, `InterviewQuestions.SearchResultLinks`, `seleniumExceptionsExamples.StaleElementReferenceExample`, `seleniumWebElementExamples.autoCompletionExamples`, `seleniumWebElementExamples.tooltipExample_usingActionClass`, `waitConceptExamples.ExplicitWait_alertIsPresent`, `waitConceptExamples.ExplicitWait_invisibilityOf`, `waitConceptExamples.ExplicitWait_presenceOfElementLocated`, `waitConceptExamples.ExplicitWait_textToBe`, `waitConceptExamples.FluentWaitExample`, `waitConceptExamples.Fluent_Wait_Function`, `waitConceptExamples.Fluent_Wait_Predicate`, `waitConceptExamples.ImplicitWait` |
| 5 | `t05_actions` | `InterviewQuestions.TextUnderlinedOrNot`, `InterviewQuestions.differentWays_GoogleSearch`, `InterviewQuestions.inputWithoutSendKeysExample`, `dragAndDropExamples.Example_moveToElement`, `dragAndDropExamples.RightClick`, `dragAndDropExamples.draggableExample_dragAndDropBy`, `dragAndDropExamples.droppableExample_clickAndHold`, `dragAndDropExamples.droppableExample_dragAndDrop`, `dragAndDropExamples.selectableExample_keyDown`, `dragAndDropExamples.sortableExample`, `robotClassExamples.RobotMouseEvent`, `seleniumWebElementExamples.tooltipExample_usingActionClass` |
| 6 | `t06_frames` | `dragAndDropExamples.draggableExample_dragAndDropBy`, `dragAndDropExamples.droppableExample_clickAndHold`, `dragAndDropExamples.droppableExample_dragAndDrop`, `dragAndDropExamples.selectableExample_keyDown`, `dragAndDropExamples.sortableExample`, `framesHandlingExamples.handlingIFrames_LetCode`, `framesHandlingExamples.handlingIFrames_TestLeaf`, `seleniumExceptionsExamples.NoSuchFrameExceptionExample` |
| 7 | `t07_windows` | `InterviewQuestions.UST_AutomationQuestion`, `windowHandlingExamples.windowHandling_LearnAutomation`, `windowHandlingExamples.windowHandling_letCode` |
| 8 | `t08_alerts` | `advanceSeleniumExamples.httpWindowAuthenicationExamples`, `dragAndDropExamples.RightClick`, `seleniumExceptionsExamples.UnhandledAlertExample`, `seleniumWebElementExamples.alertExamples`, `takesScreenShotExamples.takesScreenShotwithAlert_usingRobot`, `waitConceptExamples.ExplicitWait_alertIsPresent` |
| 9 | `t09_javascript` | `InterviewQuestions.HighLight`, `InterviewQuestions.PrintTitle`, `InterviewQuestions.differentWays_Refresh`, `InterviewQuestions.inputWithoutSendKeysExample`, `advanceSeleniumExamples.clipBoardCopyPasteExamples`, `javascriptExecutorExamples.handleSSLExamples`, `javascriptExecutorExamples.scrollDownExamples`, `robotClassExamples.scrollDownExamples_usingRobot` |
| 11 | `t11_tables` | `InterviewQuestions.ItemsPrice`, `dynamicTablesExamples.dynamicTable_TestLeaf`, `dynamicTablesExamples.dynamicTable_letCode` |
| 12 | `t12_forms` | `InterviewQuestions.differentWays_GoogleSearch`, `calendarExamples.handleCalendar_clickDatePicker`, `calendarExamples.handleCalendar_usingList`, `calendarExamples.handleCalendar_usingSendKeys`, `calendarExamples.handleCalendar_usingXpath`, `seleniumWebElementExamples.autoCompletionExamples`, `seleniumWebElementExamples.checkBoxExample`, `seleniumWebElementExamples.editFieldsExamples`, `seleniumWebElementExamples.handleDropDown_TestLeaf`, `seleniumWebElementExamples.handleDropDown_letCode`, `seleniumWebElementExamples.radioButtonExampes` |
| 13 | `t13_files` | `advanceSeleniumExamples.fileDownloadExamples`, `advanceSeleniumExamples.fileUploadExamples`, `advanceSeleniumExamples.zipFileExamples` |
| 14 | `t14_screenshots` | `practiceSelenium.SeleniumScreenShot`, `takesScreenShotExamples.cropParticularElement`, `takesScreenShotExamples.takesEntireScreen_usingAShot`, `takesScreenShotExamples.takesFullScreenShot`, `takesScreenShotExamples.takesScreenShotwithAlert_usingRobot`, `takesScreenShotExamples.takesparticularElementScreenShot` |
| 15 | `t15_cookies` | `cookiesExamples.ReadCookieDetails`, `cookiesExamples.useStoredCookie` |
| 17 | `t17_page_objects` | `InterviewQuestions.activeElementExamples` |
| 19 | `t19_parallel` | `seleniumExceptionsExamples.NoSuchSessionExceptionExample` |
| 20 | `t20_remote_grid` | `seleniumExceptionsExamples.UnreachableBrowserExample` |


Topics 10 (Shadow DOM), 16 (data-driven), 18 (BiDi) have no classic program: they are new in the
modernized path.

## By package

The old path was `Selenium_Maven/src/main/java/<package>/<Program>.java` on the `laptop-files`
branch; the new one is `src/test/java/com/lodi/selenium/classic/<package>/<Program>.java`.

### Interview questions: `InterviewQuestions`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `GetGoogleSuggestions` | 2, 4 | Google | Read Google's suggestions and click one | sleep became a wait for the list |
| `HighLight` | 9 | Google | Flash an element with JavaScript | quit added |
| `ItemsPrice` | 11 | LetCode | Sum a price column and compare with the total | quit in finally |
| `PrintTitle` | 9 | LetCode | Title through `return document.title` | quit added |
| `SearchResultLinks` | 2, 4 | Google | Print the result links | sleep became a wait |
| `TextUnderlinedOrNot` | 3, 5 | Google | `text-decoration` before and after hovering | quit added |
| `UST_AutomationQuestion` | 7 | Advance Auto Parts | Switch to a new window and back | `D:\` driver path removed; sleep became `numberOfWindowsToBe` |
| `activeElementExamples` | 2, 17 | Google | Type without locating: `activeElement()` and PageFactory | static field became an instance field with `@FindBy` |
| `differentWays_GoogleSearch` | 5, 12 | Google | 4 ways to press Enter: `Keys.ENTER`, `\n`, `submit()`, Robot | pick the way with `-Dexec.args=1..4` |
| `differentWays_Maximize` | 1 | LeafGround | 4 ways to size the window | `==start-maximized` typo fixed and the options passed to the driver |
| `differentWays_Refresh` | 1, 9 | LeafGround | 4 ways to refresh: `refresh()`, `get(url)`, JavaScript, Robot F5 | quit in finally |
| `inputWithoutSendKeysExample` | 9, 5 | Google | Enter text without `sendKeys`: JavaScript, and clipboard plus Robot | the Robot way, only a note before, is written out |

### Advanced examples: `advanceSeleniumExamples`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `AutomateWeatherApp` | 1 | a Chrome extension | Load a `.crx` and test its popup page | needs `-Dextension.weather=`; sleeps became waits |
| `ChromeExtDictionary` | 1 | a Chrome extension | Test an extension's popup and options pages | needs `-Dextension.dictionary=`; sleep became a wait |
| `clipBoardCopyPasteExamples` | 9 | clipboardjs.com | Read the system clipboard after a copy button | copied text passed to `window.open` as an argument |
| `fileDownloadExamples` | 13 | LeafGround | Download and check the file arrived | download folder set to `target/classic/downloads` with a Chrome preference; `C:\Users\...` and the sleep replaced by a `FluentWait` |
| `fileUploadExamples` | 13 | LeafGround | Upload through the OS dialog with Robot | file written under `target/classic/upload` (or `-Dupload.file=`) |
| `handleUntrustedSSL_Chrome` | 1 | badssl.com | `setAcceptInsecureCerts(true)` in Chrome | quit in finally |
| `handleUntrustedSSL_Edge` | 1 | badssl.com | The same in Edge | quit in finally |
| `handleUntrustedSSL_Firefox` | 1 | badssl.com | The same in Firefox, with `false` to show the warning page | `-Dexec.args=true` accepts |
| `httpWindowAuthenicationExamples` | 1, 8 | the-internet.herokuapp.com | Basic authentication: an extension, or Selenium 4's `HasAuthentication` | extension optional (`-Dextension.basicauth=`); the Selenium 4 way added |
| `zipFileExamples` | 13 | none (no browser) | Zip and unzip with Selenium's `Zip` class | works on a folder it creates instead of `Books.zip`; `-Dzip.file=` for your own |

### Date pickers: `calendarExamples`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `handleCalendar_clickDatePicker` | 12 | SpiceJet | Click through a two-month picker to a date | date is two months ahead instead of 2019; recursion became a loop of at most 12 months; sleeps became waits |
| `handleCalendar_usingList` | 12 | seleniumpractise blog | Pick a day from a list of cells (Firefox) | quit in finally |
| `handleCalendar_usingSendKeys` | 12 | Guru99 | Type the date and time | quit in finally |
| `handleCalendar_usingXpath` | 12 | seleniumpractise blog | Pick a day with one XPath (Firefox) | quit in finally |

### Cookies: `cookiesExamples`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `ReadCookieDetails` | 15 | Guru99 | Log in and save the session's cookies to a file | file is `target/classic/cookies/Cookies.data`; expiry saved exactly |
| `useStoredCookie` | 15 | Guru99 | Reuse the saved cookies to skip the login | opens the site before adding cookies (needed); reads the real expiry; `new Boolean` removed |

### Browser options (once DesiredCapabilities): `desiredCapabilitiesExamples`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `chromeIncognitoExamples` | 1 | chercher.tech | Chrome `--incognito` | quit added |
| `edgeIncognitoExamples` | 1 | chercher.tech | Edge InPrivate | `InPrivate` became `--inprivate` |
| `firefoxIncognitoExamples` | 1 | chercher.tech | Firefox private browsing | `-private-window` became `-private`; profile way explained |
| `operaIncognitoExamples` | 1 | chercher.tech | Opera private mode | was fully commented out (OperaDriver is gone); now `ChromeOptions` with Opera's binary from `-Dopera.binary=` |
| `runInExistingBrowserExamples` | 1, 3 | LeafGround | Attach to a running Chrome (`debuggerAddress`) and read capabilities | options now passed to the driver; e-mail is an example address |

### Mouse and keyboard actions: `dragAndDropExamples`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `Example_moveToElement` | 5 | Reliance Digital | Hover to open a menu | quit in finally |
| `RightClick` | 5, 8 | LetCode | Right-click menu, then the alert | `./drivers` path removed |
| `draggableExample_dragAndDropBy` | 5, 6 | jQuery UI | Drag by an offset | offsets are relative now; position printed before and after |
| `droppableExample_clickAndHold` | 5, 6 | jQuery UI | Drag and drop in small steps | quit in finally |
| `droppableExample_dragAndDrop` | 5, 6 | jQuery UI | Drag and drop in one call | extra `release()` removed |
| `selectableExample_keyDown` | 5, 6 | jQuery UI | Select several items with Control held | `keyUp` added |
| `sortableExample` | 5, 6 | jQuery UI | Reorder a list | `release()` added |

### Tables: `dynamicTablesExamples`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `dynamicTable_TestLeaf` | 11 | LeafGround | Headers, rows, cells; tick a row by text and by lowest value | `E:\` driver path removed |
| `dynamicTable_letCode` | 11 | LetCode | Count rows and tick a row by last name | quit in finally |

### Frames: `framesHandlingExamples`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `handlingIFrames_LetCode` | 6 | LetCode | Frame by name, inner frame by index, `parentFrame` | sample names and an example e-mail typed in |
| `handlingIFrames_TestLeaf` | 6 | LeafGround | Frame by index, nested frames, `defaultContent` | quit in finally |

### JavaScript executor: `javascriptExecutorExamples`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `handleSSLExamples` | 9 | badssl.com | Click through Safari's certificate warning with JavaScript | stops on systems other than macOS |
| `scrollDownExamples` | 9 | echoecho.com | 5 ways to scroll with JavaScript | sleeps became a print of `window.scrollY` |

### Practice: `practiceSelenium`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `SeleniumScreenShot` | 14 | LambdaTest playground | Screenshot with a time stamp, `FileHandler.copy` | saved under `target/classic/screenshots` instead of `snaps/` |

### java.awt.Robot: `robotClassExamples`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `RobotMouseEvent` | 5 | LeafGround | Move and click the real mouse (Firefox) | sleeps became `robot.delay`; quit |
| `scrollDownExamples_usingRobot` | 9 | echoecho.com | Scroll with Page Down and Page Up | sleeps became `robot.delay`; position printed |

### Selenium exceptions: `seleniumExceptionsExamples`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `ElementNotVisibleExample` | 3 | local page | Click a hidden element (now `ElementNotInteractableException`) | page ships in `src/test/resources/classic`; exception caught and named |
| `InvalidElementStateExample` | 3 | local page | `clear()` on a read-only field | page ships in `src/test/resources/classic` |
| `NoSuchElementExample` | 2 | Google | A locator that matches nothing | exception caught and named |
| `NoSuchFrameExceptionExample` | 6 | LeafGround | A frame index that does not exist | exception caught and named |
| `NoSuchSessionExceptionExample` | 1, 19 | Google | Using the driver after `quit()` | exception caught and named |
| `StaleElementReferenceExample` | 3, 4 | Google | An element from a page that was replaced | exception caught and named |
| `UnhandledAlertExample` | 8 | LeafGround | Clicking while an alert is open | exception caught; alert text printed |
| `UnreachableBrowserExample` | 20 | none | A browser that cannot be reached | asks a dead address instead of Internet Explorer (`-Dexec.args=ie` for IE) |

### Web elements: `seleniumWebElementExamples`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `alertExamples` | 8 | LeafGround | Alert, confirm, prompt, multi-line and an HTML "sweet alert" | quit in finally |
| `autoCompletionExamples` | 12, 4 | LeafGround | Pick from auto-complete suggestions | wait for the suggestions added |
| `buttonExamples` | 3 | LeafGround | Position, colour and size of a button | `getRect()` added |
| `checkBoxExample` | 12, 3 | LeafGround | Tick, read and untick check boxes | quit in finally |
| `editFieldsExamples` | 12, 3 | LeafGround | Type, append, read, clear, enabled | `getAttribute` became `getDomProperty`; example e-mail |
| `handleDropDown_TestLeaf` | 12 | LeafGround | `Select`: by value, text, typing; multi-select | quit in finally |
| `handleDropDown_letCode` | 12 | LetCode, Semantic UI | `Select`, and a drop-down built from divs | quit in finally |
| `hyperLinkExamples` | 2, 3 | LeafGround | Links: click, `href`, broken link, count | `getAttribute` became `getDomAttribute` |
| `radioButtonExampes` | 12 | LeafGround | Radio buttons and `isSelected` | quit in finally |
| `tooltipExample_usingActionClass` | 5, 4 | demoqa | Tooltip by hovering | `close()` became `quit()` |
| `tooltipExample_usingTitleAttribute` | 3 | seleniumpractise blog | Tooltip from an attribute | `getAttribute` became `getDomAttribute` |

### Screenshots: `takesScreenShotExamples`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `cropParticularElement` | 14 | demoqa | Element screenshot by cutting it out of a window screenshot (commons-io `FileUtils`) | saved under `target/classic/screenshots` instead of `D:\` |
| `takesEntireScreen_usingAShot` | 14 | demoqa | Full page with AShot | saved under `target/classic/screenshots` |
| `takesFullScreenShot` | 14 | demoqa | Window screenshot with `FileHandler` | saved under `target/classic/screenshots` |
| `takesScreenShotwithAlert_usingRobot` | 14, 8 | demoqa | Whole screen with Robot while an alert is open | saved under `target/classic/screenshots` |
| `takesparticularElementScreenShot` | 14 | demoqa | Element screenshot, Selenium 4 way | cast removed; saved under `target/classic/screenshots` |

### Waits: `waitConceptExamples`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `ExplicitWait_alertIsPresent` | 4, 8 | LetCode | Wait for an alert | quit in finally |
| `ExplicitWait_invisibilityOf` | 4 | LeafGround | Wait for a button to disappear and a text to appear | quit in finally |
| `ExplicitWait_presenceOfElementLocated` | 4 | LeafGround | `textToBe` and `presenceOfElementLocated` | quit in finally |
| `ExplicitWait_textToBe` | 4 | LeafGround | Wait for a text, then the alert | sleep became `alertIsPresent` |
| `FluentWaitExample` | 4 | PHPTravels demo | Fluent wait after a login | anonymous class became a lambda |
| `Fluent_Wait_Function` | 4 | seleniumpractise blog | Fluent wait returning an element | Guava `Function` became `java.util.function.Function`; polls every second |
| `Fluent_Wait_Predicate` | 4 | seleniumpractise blog | Fluent wait returning true or false | Guava `Predicate` became a `Function<WebDriver, Boolean>`, and the wait now runs |
| `ImplicitWait` | 4 | redBus | Implicit, page load and script timeouts | 300 s became 30 s; `setScriptTimeout` became `scriptTimeout` |

### Windows: `windowHandlingExamples`

| Program | Topic | Site | What it shows | Changed for Selenium 4 / Java 25 |
| --- | --- | --- | --- | --- |
| `windowHandling_LearnAutomation` | 7 | Naukri | Close every pop-up with an Iterator | `D:\` driver path removed |
| `windowHandling_letCode` | 7 | LetCode | Switch windows by index | wait for the second window added |
## Also from the laptop

- `seleniumBasics.java`: its two laptop changes went into `t01_first_script/FirstScript`, which is the
  modernized `seleniumBasics`: the separator line before the title check is kept, and the driver path
  it commented out is what Selenium Manager already removed.
- `src/test/resources/classic/HiddenField.html`: a small page for the two exception examples that
  used a `HiddenField.html` from the laptop's Documents folder.
- `pom.xml`: AShot (for `takesEntireScreen_usingAShot`) and commons-io (for `cropParticularElement`)
  are back, in test scope, at their current versions. WebDriverManager and TestNG from the laptop pom
  are not: Selenium Manager replaces WebDriverManager, and this repository runs on JUnit.
