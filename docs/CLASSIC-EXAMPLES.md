# Classic examples: more ways to do each topic

In December 2026 the laptop copy of this repository still held 83 `main()` programs that had never
been committed (pushed to the `laptop-files` branch first, in the old `Selenium_Maven/src/main/java`
folder). They are now part of the learning path, in
`src/test/java/com/lodi/selenium/classic/<package>/`, with their package and class names kept.

They are a **second way** next to the numbered topics: the topic packages (`t01` to `t20`) are
JUnit tests, while these are plain programs the way they were first written, against the public
practice sites of the time (LetCode, LeafGround, demoqa, jQuery UI, Guru99 and others). Many are
interview questions, and many show **different ways** to do one thing (`differentWays_*`, four date
pickers, two tooltips, three fluent waits, five screenshot ways...).

## Local by default, live when you ask

Public sites change, add bot checks or go offline (several of these have redesigned since), so
every program now opens a **local copy** of the page it was written for by default: small pages
under `src/test/resources/site/classic/<site>/` that keep the ids, names and structure the
program's locators expect, served on `127.0.0.1` by the same `PracticeSite` the tests use. The
original site is kept:

| You want | Run with |
| --- | --- |
| the local page (default, works offline) | nothing extra |
| the live site the program was written for | `-Dclassic.live=true` |
| any other address (programs that open one page) | `-Durl=https://...` |
| to watch the browser / to hide it | `-Dheadless=false` / `-Dheadless=true` (default: visible on a laptop, headless on CI) |

Each program now **checks** what it teaches (`Classic.check`): the alert text, the selected
options, the file that was downloaded, the picture that was saved, the exception that was thrown...
A failed check stops the program with `AssertionError: Check failed: ...` (and a non-zero exit code
from `exec:java`), so a run that only printed something is never mistaken for a run that worked.
Where the laptop printed "Pass"/"Fail", the check now does that job.

The certificate examples use a local HTTPS page with a self-signed certificate that the program
makes for `127.0.0.1` with the JDK's `keytool` (in `target/classic/ssl`), the stand-in for
badssl.com. The basic-authentication example uses the practice site's `/basic_auth` page, which asks
for `admin`/`admin` like the-internet.herokuapp.com.

## What changed so they work with Selenium 4.55 and Java 25

- No `System.setProperty("webdriver.chrome.driver", "D:\\...")`: Selenium Manager finds the driver.
- `new ChromeDriver()` became `new ChromeDriver(Classic.chromeOptions())` (and the same for Firefox
  and Edge): the same browser, with headless and the window size set, so CI can run it.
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
  was commented out because it did not compile, a label asked whether it was enabled instead of the
  field after it, a date typed in one country's order).

Every class starts with a Javadoc that says what it teaches, what it checks, and how it differs
from the tested version of the same topic.

## How to run one

```
./mvnw -q test-compile exec:java -Dexec.mainClass=com.lodi.selenium.classic.waitConceptExamples.ImplicitWait
./mvnw -q test-compile exec:java -Dexec.mainClass=com.lodi.selenium.classic.InterviewQuestions.differentWays_GoogleSearch -Dexec.args=3
./mvnw -q test-compile exec:java -Dexec.mainClass=com.lodi.selenium.classic.seleniumWebElementExamples.alertExamples -Dclassic.live=true
```

On Windows use `mvnw.cmd`. To run all of them the way CI does:

```
./mvnw test -Dtest=ClassicProgramsRunTest                       # all 83, local pages
./mvnw test -Dtest=ClassicProgramsRunTest -Dclassic.only=desktop -Dheadless=false   # only the Robot/clipboard ones
./mvnw test -Dtest=ClassicProgramsRunTest -Dclassic.only=ItemsPrice,ImplicitWait     # some by name
./mvnw test -Dtest=ClassicProgramsRunTest -Dclassic.live=true    # all 83 on the live sites
```

## How CI runs them

| Job | What runs | Blocks the PR? |
| --- | --- | --- |
| `verify (ubuntu-latest)`, `verify (windows-latest)` | `ClassicProgramsRunTest` runs all 83 programs' `main()` headless on the local pages, inside `./mvnw verify`; it also fails if one of the 83 goes missing. One program also runs through `exec:java`. The job summary lists what was skipped. | yes |
| `classic desktop programs (Robot, clipboard, xvfb)` | the 8 `@NeedsDesktop` programs, on a virtual screen (Xvfb + Fluxbox) with a visible browser and `-Dclassic.desktop=required`, so a missing desktop fails instead of skipping | yes |
| `classic programs on live sites` | all 83 with `-Dclassic.live=true` on Xvfb, every Monday and by hand (Actions, CI, Run workflow) | no: the sites are not ours |
| `classic Safari program (macOS)` | `handleSSLExamples` on Safari, every Monday and by hand | no: Safari's warning page is not a documented interface, and macOS runners can queue for a long time |

Programs that use `java.awt.Robot` or the system clipboard need a screen and a visible, focused
browser. In the headless `verify` jobs they print `Skipped: ... needs a desktop` (whole programs
show as skipped; programs where only one way uses Robot run the other ways and skip that one), and
the desktop job runs them for real.

### Files and browsers that are not in the repository

| Program | Needs | Pass it with | In CI |
| --- | --- | --- | --- |
| `advanceSeleniumExamples.AutomateWeatherApp` | a weather Chrome extension (`.crx`) | `-Dextension.weather=<path>` | prints `Skipped: needs the weather extension (.crx)` |
| `advanceSeleniumExamples.ChromeExtDictionary` | a dictionary Chrome extension (`.crx`) | `-Dextension.dictionary=<path>` | prints `Skipped: needs the dictionary extension (.crx)` |
| `advanceSeleniumExamples.httpWindowAuthenicationExamples` | optional: a basic-auth Chrome extension (`.crx`); without it Selenium 4's `HasAuthentication` is used | `-Dextension.basicauth=<path>` | runs the `HasAuthentication` way |
| `desiredCapabilitiesExamples.operaIncognitoExamples` | Opera installed | `-Dopera.binary=<path to opera.exe>` | prints `Skipped: needs Opera's program file` |
| `javascriptExecutorExamples.handleSSLExamples` | Safari (macOS only) | run on a Mac | `Skipped: needs Safari` on Ubuntu and Windows; runs in the macOS job |
| `desiredCapabilitiesExamples.runInExistingBrowserExamples` | optional: your own Chrome started with `--remote-debugging-port` | `-Ddebugger.address=localhost:9222` | starts its own Chrome with a debugging port and attaches to it |
| `advanceSeleniumExamples.zipFileExamples` | optional: your own `.zip` to unzip | `-Dzip.file=<path>` | zips and unzips a folder it makes |
| `advanceSeleniumExamples.fileUploadExamples` | optional: the file to upload | `-Dupload.file=<path>` | uploads a file it writes (desktop job) |
| `cookiesExamples.useStoredCookie` | the file `ReadCookieDetails` writes | runs `ReadCookieDetails` first when the file is missing | runs |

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

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `GetGoogleSuggestions` | 2, 4 | `google/index.html` / Google | Read Google's suggestions and click one | sleep became a wait for the list | verify |
| `HighLight` | 9 | `google/index.html` / Google | Flash an element with JavaScript | quit added | verify |
| `ItemsPrice` | 11 | `letcode/table.html` / LetCode | Sum a price column and compare with the total | quit in finally | verify |
| `PrintTitle` | 9 | `letcode/index.html` / LetCode | Title through `return document.title` | quit added | verify |
| `SearchResultLinks` | 2, 4 | `google/index.html` / Google | Print the result links | sleep became a wait | verify |
| `TextUnderlinedOrNot` | 3, 5 | `google/index.html` / Google | `text-decoration` before and after hovering | quit added | verify |
| `UST_AutomationQuestion` | 7 | `ust/home.html` / Advance Auto Parts | Switch to a new window and back | `D:\` driver path removed; sleep became `numberOfWindowsToBe` | verify |
| `activeElementExamples` | 2, 17 | `google/index.html` / Google | Type without locating: `activeElement()` and PageFactory | static field became an instance field with `@FindBy` | verify |
| `differentWays_GoogleSearch` | 5, 12 | `google/index.html` / Google | 4 ways to press Enter: `Keys.ENTER`, `\n`, `submit()`, Robot | pick the way with `-Dexec.args=1..4` | verify; Robot way in desktop job |
| `differentWays_Maximize` | 1 | `leafground/home.html` / LeafGround | 4 ways to size the window | `==start-maximized` typo fixed and the options passed to the driver | verify |
| `differentWays_Refresh` | 1, 9 | `leafground/home.html` / LeafGround | 4 ways to refresh: `refresh()`, `get(url)`, JavaScript, Robot F5 | quit in finally | verify; Robot way in desktop job |
| `inputWithoutSendKeysExample` | 9, 5 | `google/index.html` / Google | Enter text without `sendKeys`: JavaScript, and clipboard plus Robot | the Robot way, only a note before, is written out | verify; Robot way in desktop job |

### Advanced examples: `advanceSeleniumExamples`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `AutomateWeatherApp` | 1 | a Chrome extension (no local copy) | Load a `.crx` and test its popup page | needs `-Dextension.weather=`; sleeps became waits | skipped: needs the file |
| `ChromeExtDictionary` | 1 | a Chrome extension (no local copy) | Test an extension's popup and options pages | needs `-Dextension.dictionary=`; sleep became a wait | skipped: needs the file |
| `clipBoardCopyPasteExamples` | 9 | `clipboardjs/index.html` / clipboardjs.com | Read the system clipboard after a copy button | copied text passed to `window.open` as an argument | desktop job |
| `fileDownloadExamples` | 13 | `leafground/download.html` / LeafGround | Download and check the file arrived | download folder set to `target/classic/downloads` with a Chrome preference; `C:\Users\...` and the sleep replaced by a `FluentWait` | verify |
| `fileUploadExamples` | 13 | `leafground/upload.html` / LeafGround | Upload through the OS dialog with Robot | file written under `target/classic/upload` (or `-Dupload.file=`) | desktop job |
| `handleUntrustedSSL_Chrome` | 1 | local self-signed HTTPS page / badssl.com | `setAcceptInsecureCerts(true)` in Chrome | quit in finally | verify |
| `handleUntrustedSSL_Edge` | 1 | local self-signed HTTPS page / badssl.com | The same in Edge | quit in finally | verify |
| `handleUntrustedSSL_Firefox` | 1 | local self-signed HTTPS page / badssl.com | The same in Firefox, with `false` to show the warning page | `-Dexec.args=true` accepts | verify |
| `httpWindowAuthenicationExamples` | 1, 8 | `/basic_auth` / the-internet.herokuapp.com | Basic authentication: an extension, or Selenium 4's `HasAuthentication` | extension optional (`-Dextension.basicauth=`); the Selenium 4 way added | verify |
| `zipFileExamples` | 13 | none (no browser) | Zip and unzip with Selenium's `Zip` class | works on a folder it creates instead of `Books.zip`; `-Dzip.file=` for your own | verify |

### Date pickers: `calendarExamples`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `handleCalendar_clickDatePicker` | 12 | `spicejet/index.html` / SpiceJet | Click through a two-month picker to a date | date is two months ahead instead of 2019; recursion became a loop of at most 12 months; sleeps became waits | verify |
| `handleCalendar_usingList` | 12 | `seleniumpractise/calendar.html` / seleniumpractise blog | Pick a day from a list of cells (Firefox) | quit in finally | verify |
| `handleCalendar_usingSendKeys` | 12 | `guru99/test.html` / Guru99 | Type the date and time | quit in finally | verify |
| `handleCalendar_usingXpath` | 12 | `seleniumpractise/calendar.html` / seleniumpractise blog | Pick a day with one XPath (Firefox) | quit in finally | verify |

### Cookies: `cookiesExamples`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `ReadCookieDetails` | 15 | `guru99/selenium_aut.html` / Guru99 | Log in and save the session's cookies to a file | file is `target/classic/cookies/Cookies.data`; expiry saved exactly | verify |
| `useStoredCookie` | 15 | `guru99/selenium_aut.html` / Guru99 | Reuse the saved cookies to skip the login | opens the site before adding cookies (needed); reads the real expiry; `new Boolean` removed | verify |

### Browser options (once DesiredCapabilities): `desiredCapabilitiesExamples`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `chromeIncognitoExamples` | 1 | `index.html` / chercher.tech | Chrome `--incognito` | quit added | verify |
| `edgeIncognitoExamples` | 1 | `index.html` / chercher.tech | Edge InPrivate | `InPrivate` became `--inprivate` | verify |
| `firefoxIncognitoExamples` | 1 | `index.html` / chercher.tech | Firefox private browsing | `-private-window` became `-private`; profile way explained | verify |
| `operaIncognitoExamples` | 1 | `index.html` / chercher.tech | Opera private mode | was fully commented out (OperaDriver is gone); now `ChromeOptions` with Opera's binary from `-Dopera.binary=` | skipped: needs the file |
| `runInExistingBrowserExamples` | 1, 3 | `leafground/Edit.html` / LeafGround | Attach to a running Chrome (`debuggerAddress`) and read capabilities | options now passed to the driver; e-mail is an example address | verify |

### Mouse and keyboard actions: `dragAndDropExamples`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `Example_moveToElement` | 5 | `reliance/index.html` / Reliance Digital | Hover to open a menu | quit in finally | verify |
| `RightClick` | 5, 8 | `letcode/contextmenu.html` / LetCode | Right-click menu, then the alert | `./drivers` path removed | verify |
| `draggableExample_dragAndDropBy` | 5, 6 | `jqueryui/draggable.html` / jQuery UI | Drag by an offset | offsets are relative now; position printed before and after | verify |
| `droppableExample_clickAndHold` | 5, 6 | `jqueryui/droppable.html` / jQuery UI | Drag and drop in small steps | quit in finally | verify |
| `droppableExample_dragAndDrop` | 5, 6 | `jqueryui/droppable.html` / jQuery UI | Drag and drop in one call | extra `release()` removed | verify |
| `selectableExample_keyDown` | 5, 6 | `jqueryui/selectable.html` / jQuery UI | Select several items with Control held | `keyUp` added | verify |
| `sortableExample` | 5, 6 | `jqueryui/sortable.html` / jQuery UI | Reorder a list | `release()` added | verify |

### Tables: `dynamicTablesExamples`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `dynamicTable_TestLeaf` | 11 | `leafground/table.html` / LeafGround | Headers, rows, cells; tick a row by text and by lowest value | `E:\` driver path removed | verify |
| `dynamicTable_letCode` | 11 | `letcode/table.html` / LetCode | Count rows and tick a row by last name | quit in finally | verify |

### Frames: `framesHandlingExamples`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `handlingIFrames_LetCode` | 6 | `letcode/frame.html` / LetCode | Frame by name, inner frame by index, `parentFrame` | sample names and an example e-mail typed in | verify |
| `handlingIFrames_TestLeaf` | 6 | `leafground/frame.html` / LeafGround | Frame by index, nested frames, `defaultContent` | quit in finally | verify |

### JavaScript executor: `javascriptExecutorExamples`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `handleSSLExamples` | 9 | local self-signed HTTPS page / badssl.com | Click through Safari's certificate warning with JavaScript | stops on systems other than macOS | macOS job (skipped elsewhere: needs Safari) |
| `scrollDownExamples` | 9 | `echoecho/htmlforms11.html` / echoecho.com | 5 ways to scroll with JavaScript | sleeps became a print of `window.scrollY` | verify |

### Practice: `practiceSelenium`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `SeleniumScreenShot` | 14 | `lambdatest/selenium-playground.html` / LambdaTest playground | Screenshot with a time stamp, `FileHandler.copy` | saved under `target/classic/screenshots` instead of `snaps/` | verify |

### java.awt.Robot: `robotClassExamples`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `RobotMouseEvent` | 5 | `leafground/Edit.html` / LeafGround | Move and click the real mouse (Firefox) | sleeps became `robot.delay`; quit | desktop job |
| `scrollDownExamples_usingRobot` | 9 | `echoecho/htmlforms11.html` / echoecho.com | Scroll with Page Down and Page Up | sleeps became `robot.delay`; position printed | desktop job |

### Selenium exceptions: `seleniumExceptionsExamples`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `ElementNotVisibleExample` | 3 | `HiddenField.html` / local page | Click a hidden element (now `ElementNotInteractableException`) | page ships in `src/test/resources/classic`; exception caught and named | verify |
| `InvalidElementStateExample` | 3 | `HiddenField.html` / local page | `clear()` on a read-only field | page ships in `src/test/resources/classic` | verify |
| `NoSuchElementExample` | 2 | `google/index.html` / Google | A locator that matches nothing | exception caught and named | verify |
| `NoSuchFrameExceptionExample` | 6 | `leafground/frame.html` / LeafGround | A frame index that does not exist | exception caught and named | verify |
| `NoSuchSessionExceptionExample` | 1, 19 | `google/index.html` / Google | Using the driver after `quit()` | exception caught and named | verify |
| `StaleElementReferenceExample` | 3, 4 | `google/index.html` / Google | An element from a page that was replaced | exception caught and named | verify |
| `UnhandledAlertExample` | 8 | `leafground/Alert.html` / LeafGround | Clicking while an alert is open | exception caught; alert text printed | verify |
| `UnreachableBrowserExample` | 20 | `google/index.html` / none | A browser that cannot be reached | asks a dead address instead of Internet Explorer (`-Dexec.args=ie` for IE) | verify |

### Web elements: `seleniumWebElementExamples`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `alertExamples` | 8 | `leafground/Alert.html` / LeafGround | Alert, confirm, prompt, multi-line and an HTML "sweet alert" | quit in finally | verify |
| `autoCompletionExamples` | 12, 4 | `leafground/autoComplete.html` / LeafGround | Pick from auto-complete suggestions | wait for the suggestions added | verify |
| `buttonExamples` | 3 | `leafground/Button.html` / LeafGround | Position, colour and size of a button | `getRect()` added | verify |
| `checkBoxExample` | 12, 3 | `leafground/checkbox.html` / LeafGround | Tick, read and untick check boxes | quit in finally | verify |
| `editFieldsExamples` | 12, 3 | `leafground/Edit.html` / LeafGround | Type, append, read, clear, enabled | `getAttribute` became `getDomProperty`; example e-mail | verify |
| `handleDropDown_TestLeaf` | 12 | `leafground/Dropdown.html` / LeafGround | `Select`: by value, text, typing; multi-select | quit in finally | verify |
| `handleDropDown_letCode` | 12 | `letcode/dropdowns.html` / LetCode, Semantic UI | `Select`, and a drop-down built from divs | quit in finally | verify |
| `hyperLinkExamples` | 2, 3 | `leafground/Link.html` / LeafGround | Links: click, `href`, broken link, count | `getAttribute` became `getDomAttribute` | verify |
| `radioButtonExampes` | 12 | `leafground/radio.html` / LeafGround | Radio buttons and `isSelected` | quit in finally | verify |
| `tooltipExample_usingActionClass` | 5, 4 | `demoqa/tool-tips.html` / demoqa | Tooltip by hovering | `close()` became `quit()` | verify |
| `tooltipExample_usingTitleAttribute` | 3 | `seleniumpractise/bootstrap-tooltip.html` / seleniumpractise blog | Tooltip from an attribute | `getAttribute` became `getDomAttribute` | verify |

### Screenshots: `takesScreenShotExamples`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `cropParticularElement` | 14 | `demoqa/index.html` / demoqa | Element screenshot by cutting it out of a window screenshot (commons-io `FileUtils`) | saved under `target/classic/screenshots` instead of `D:\` | verify |
| `takesEntireScreen_usingAShot` | 14 | `demoqa/alerts.html` / demoqa | Full page with AShot | saved under `target/classic/screenshots` | verify |
| `takesFullScreenShot` | 14 | `demoqa/alerts.html` / demoqa | Window screenshot with `FileHandler` | saved under `target/classic/screenshots` | verify |
| `takesScreenShotwithAlert_usingRobot` | 14, 8 | `demoqa/alerts.html` / demoqa | Whole screen with Robot while an alert is open | saved under `target/classic/screenshots` | desktop job |
| `takesparticularElementScreenShot` | 14 | `demoqa/index.html` / demoqa | Element screenshot, Selenium 4 way | cast removed; saved under `target/classic/screenshots` | verify |

### Waits: `waitConceptExamples`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `ExplicitWait_alertIsPresent` | 4, 8 | `letcode/waits.html` / LetCode | Wait for an alert | quit in finally | verify |
| `ExplicitWait_invisibilityOf` | 4 | `leafground/disapper.html` / LeafGround | Wait for a button to disappear and a text to appear | quit in finally | verify |
| `ExplicitWait_presenceOfElementLocated` | 4 | `leafground/appear.html` / LeafGround | `textToBe` and `presenceOfElementLocated` | quit in finally | verify |
| `ExplicitWait_textToBe` | 4 | `leafground/TextChange.html` / LeafGround | Wait for a text, then the alert | sleep became `alertIsPresent` | verify |
| `FluentWaitExample` | 4 | `phptravels/login.html` / PHPTravels demo | Fluent wait after a login | anonymous class became a lambda | verify |
| `Fluent_Wait_Function` | 4 | `seleniumpractise/explicit-wait.html` / seleniumpractise blog | Fluent wait returning an element | Guava `Function` became `java.util.function.Function`; polls every second | verify |
| `Fluent_Wait_Predicate` | 4 | `seleniumpractise/explicit-wait.html` / seleniumpractise blog | Fluent wait returning true or false | Guava `Predicate` became a `Function<WebDriver, Boolean>`, and the wait now runs | verify |
| `ImplicitWait` | 4 | `redbus/index.html` / redBus | Implicit, page load and script timeouts | 300 s became 30 s; `setScriptTimeout` became `scriptTimeout` | verify |

### Windows: `windowHandlingExamples`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `windowHandling_LearnAutomation` | 7 | `naukri/index.html` / Naukri | Close every pop-up with an Iterator | `D:\` driver path removed | verify |
| `windowHandling_letCode` | 7 | `letcode/windows.html` / LetCode | Switch windows by index | wait for the second window added | verify |
## Also from the laptop

- `seleniumBasics.java`: its two laptop changes went into `t01_first_script/FirstScript`, which is the
  modernized `seleniumBasics`: the separator line before the title check is kept, and the driver path
  it commented out is what Selenium Manager already removed.
- `src/test/resources/site/classic/HiddenField.html`: a small page for the two exception examples that
  used a `HiddenField.html` from the laptop's Documents folder.
- `src/test/resources/site/classic/`: the local copies of the practice pages (see "Local by default"),
  with a list at `classic/index.html`.
- `pom.xml`: AShot (for `takesEntireScreen_usingAShot`) and commons-io (for `cropParticularElement`)
  are back, in test scope, at their current versions. WebDriverManager and TestNG from the laptop pom
  are not: Selenium Manager replaces WebDriverManager, and this repository runs on JUnit.
