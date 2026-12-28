# Classic examples: more ways to do each topic

In December 2026 the laptop copy of this repository still held 83 `main()` programs that had never
been committed (pushed to the `laptop-files` branch first, in the old `Selenium_Maven/src/main/java`
folder). They are now part of the learning path, in
`src/test/java/io/github/logeshlodi/selenium/classic/<package>/`. In December 2026 their packages and
classes were renamed to the shared naming convention (a lowercase topic package, a PascalCase class
name ending in `Example`); the [old names](#old-and-new-names) are listed at the end of this page.

One more program, `calendars.FlightSearchDatePickerExample`, was restored from the old version in
December 2026 (see [Restored from the old version](#restored-from-the-old-version)), and 14 more were
written in December 2026 for the common controls none of them covered (see
[Added for every common control](#added-for-every-common-control-december-2026)), so the package now holds 98.

They are a **second way** next to the numbered topics: the topic packages (`lesson01` to `lesson20`) are
JUnit tests, while these are plain programs the way they were first written, against the public
practice sites of the time (LetCode, LeafGround, demoqa, jQuery UI, Guru99 and others). Many are
interview questions, and many show **different ways** to do one thing (`WaysTo*Example`, four date
pickers, two tooltips, three fluent waits, five screenshot ways...).

## Local by default, live when you ask

Public sites change, add bot checks or go offline (several of these have redesigned since), so
every program now opens a **local copy** of the page it was written for by default: small pages
under `src/test/resources/site/classic/<site>/` that keep the ids, names and structure the
program's locators expect, served on `127.0.0.1` by the same `PracticeSite` the tests use. The
live site is kept (the original one, or a similar practice page where the original is gone):

| You want | Run with |
| --- | --- |
| the local page (default, works offline) | nothing extra |
| the live site (see "Live sites, checked in December 2026") | `-Dclassic.live=true` |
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

## Live sites, checked in December 2026

In December 2026 the weekly live run found 40 of the 83 programs failing on their live sites,
because the pages had changed or gone, not because of Selenium. Each one now works on a live page
again, keeping what it teaches:

- **Fixed in place (the site is still there):** LetCode (`ItemsPriceTotalExample`, `TableRowCheckboxExample`,
  `NestedFramesExample`, `SwitchWindowsByIndexExample`) and demoqa (`TooltipHoverExample`,
  `CropElementScreenshotExample`, `ElementScreenshotExample`). Adverts now cover parts of those
  pages, so programs show how to get past them (scroll to the middle, click with JavaScript as a
  last resort, switch frames by element, hide a banner that lies over a link).
- **LeafGround's new pages:** LeafGround replaced its old `pages/*.html` with `*.xhtml` pages that
  have the same tasks. `TextFieldExample`, `AttachToRunningBrowserExample`, `RobotMouseClickExample`
  (`input.xhtml`), `ButtonExample` (`button.xhtml`), `HyperlinkExample` (`link.xhtml`),
  `FramesByIndexExample` and `NoSuchFrameExample` (`frame.xhtml`) use them. Their ids
  are made up by the page framework, so the programs find each field from its heading.
- **Moved to a similar practice page** where the old page has no new version, or the new one
  cannot be driven the same way (LeafGround's new check boxes and drop-downs are drawn by its
  framework, so `Select` and `isSelected` do not work there):
  - [the-internet.herokuapp.com](https://the-internet.herokuapp.com/) (kept by Sauce Labs): alerts,
    a modal window, dynamic controls and loading, tables, upload, login, context menu, hovers;
  - Selenium's own test pages on [selenium.dev](https://www.selenium.dev/selenium/web/web-form.html):
    check boxes, radio buttons, drop-downs, downloads;
  - [jQuery UI's demos](https://jqueryui.com/): auto-complete, tooltip, the date pickers;
  - [Wikipedia's portal](https://www.wikipedia.org/) for the Google programs that search: Google now
    shows a bot check to the browser in CI. The programs that only open Google's home page still
    pass there and keep it.

Each class's Javadoc has a "Dec 2026" paragraph with what changed and why, and the tables below
name the new page. The local copies follow the new pages, so the local and live runs use the same
locators. Uploads choose the file but do not send it, so nothing of yours goes to a public site.

## What changed so they work with Selenium 4.55 and Java 25

- No `System.setProperty("webdriver.chrome.driver", "D:\\...")`: Selenium Manager finds the driver.
- `new ChromeDriver()` became `new ChromeDriver(Classic.chromeOptions())` (and the same for Firefox
  and Edge): the same browser, with headless and the window size set, so CI can run it.
- `Thread.sleep` replaced by explicit waits wherever the program waited for the page. Robot programs
  use Robot's own `delay`; `HighlightElementExample` keeps its 250 ms pauses because they are the flashing effect.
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
./mvnw -q test-compile exec:java -Dexec.mainClass=io.github.logeshlodi.selenium.classic.waits.ImplicitWaitExample
./mvnw -q test-compile exec:java -Dexec.mainClass=io.github.logeshlodi.selenium.classic.interview.WaysToPressEnterExample -Dexec.args=3
./mvnw -q test-compile exec:java -Dexec.mainClass=io.github.logeshlodi.selenium.classic.webelements.AlertExample -Dclassic.live=true
```

On Windows use `mvnw.cmd`. To run all of them the way CI does:

```
./mvnw test -Dtest=ClassicProgramsRunTest                       # all 98, local pages
./mvnw test -Dtest=ClassicProgramsRunTest -Dclassic.only=desktop -Dheadless=false   # only the Robot/clipboard ones
./mvnw test -Dtest=ClassicProgramsRunTest -Dclassic.only=ItemsPriceTotalExample,ImplicitWaitExample     # some by name
./mvnw test -Dtest=ClassicProgramsRunTest -Dclassic.live=true    # all 98 on the live sites
```

## How CI runs them

| Job | What runs | Blocks the PR? |
| --- | --- | --- |
| `verify (ubuntu-latest)`, `verify (windows-latest)` | `ClassicProgramsRunTest` runs all 98 programs' `main()` headless on the local pages, inside `./mvnw verify`; it also fails if one of the 98 goes missing. One program also runs through `exec:java`. The job summary lists what was skipped. | yes |
| `classic desktop programs (Robot, clipboard, xvfb)` | the 8 `@NeedsDesktop` programs, on a virtual screen (Xvfb + Fluxbox) with a visible browser and `-Dclassic.desktop=required`, so a missing desktop fails instead of skipping | yes |
| `classic Opera program (Opera + operadriver, xvfb)` | `capabilities.OperaPrivateExample`: installs Opera from Opera's apt repository and the operadriver made for it (`.github/scripts/install-opera.sh`), then runs the program; fails if it was skipped | yes |
| `classic programs on live sites` | all 98 with `-Dclassic.live=true` on Xvfb (Opera installed as above), every Monday and by hand (Actions, CI, Run workflow); fails if any program but the Safari one is skipped | no: the sites are not ours |
| `classic Safari program (macOS)` | `SafariCertificateWarningExample` on Safari, every Monday and by hand | no: Safari's warning page is not a documented interface, and macOS runners can queue for a long time |

Programs that use `java.awt.Robot` or the system clipboard need a screen and a visible, focused
browser. In the headless `verify` jobs they print `Skipped: ... needs a desktop` (whole programs
show as skipped; programs where only one way uses Robot run the other ways and skip that one), and
the desktop job runs them for real.

### Files and browsers that are not in the repository

| Program | Needs | Pass it with | In CI |
| --- | --- | --- | --- |
| `advanced.HttpBasicAuthenticationExample` | optional: a basic-auth Chrome extension (`.crx`); without it Selenium 4's `HasAuthentication` is used | `-Dextension.basicauth=<path>` | runs the `HasAuthentication` way |
| `capabilities.OperaPrivateExample` | Opera installed, and Opera's operadriver for that version (github.com/operasoftware/operachromiumdriver/releases) | `-Dopera.binary=<path to opera.exe> -Dopera.driver=<path to operadriver>` | `Skipped: needs Opera's program file` in `verify`; runs in the Opera job and the live job, which install both |
| `javascript.SafariCertificateWarningExample` | Safari (macOS only) | run on a Mac | `Skipped: needs Safari` on Ubuntu and Windows; runs in the macOS job |
| `capabilities.AttachToRunningBrowserExample` | optional: your own Chrome started with `--remote-debugging-port` | `-Ddebugger.address=localhost:9222` | starts its own Chrome with a debugging port and attaches to it |
| `advanced.ZipFileExample` | optional: your own `.zip` to unzip | `-Dzip.file=<path>` | zips and unzips a folder it makes |
| `advanced.FileUploadRobotExample` | optional: the file to upload | `-Dupload.file=<path>` | uploads a file it writes (desktop job) |
| `cookies.UseStoredCookiesExample` | the file `SaveCookiesExample` writes | runs `SaveCookiesExample` first when the file is missing | runs |

### Chrome extensions (December 2026)

`advanced.WeatherExtensionExample` and `advanced.DictionaryExtensionExample` (laptop names
`AutomateWeatherApp` and `ChromeExtDictionary`) used to load third-party extensions from `.crx` files
that were never in the repository, so they were skipped everywhere but the laptop. They could not
have run on current Chrome anyway: branded Chrome 137 and later ignore `--load-extension`, which
`ChromeOptions.addExtensions(crx)` relies on, and the dictionary extension was Manifest V2, which
Chrome no longer runs.

They now load two tiny Manifest V3 extensions written for this repository, in
`src/test/resources/extensions/` (`weather-panel`: a place, a sample reading and a search box;
`word-lookup`: a popup that defines a word and an options page that picks the language). The
programs install them with `driver.installWebExtension(path)` over WebDriver BiDi
(`Classic.chromeOptionsForExtensions()`: `enableBiDi()`, `--enable-unsafe-extension-debugging`,
`--remote-debugging-pipe`), read the extension's id from the answer and open its pages. They run in
every job, headless too, on Linux and Windows. Each program's Javadoc keeps the old `.crx` way.
`*.crx` stays ignored by git.

## By topic

Each topic's tested version first, then the classic programs that show another way.

| # | Tested version | Classic programs |
| --- | --- | --- |
| 1 | `lesson01_first_script` | `interview.WaysToMaximizeExample`, `interview.WaysToRefreshExample`, `advanced.WeatherExtensionExample`, `advanced.DictionaryExtensionExample`, `advanced.UntrustedCertificateChromeExample`, `advanced.UntrustedCertificateEdgeExample`, `advanced.UntrustedCertificateFirefoxExample`, `advanced.HttpBasicAuthenticationExample`, `capabilities.ChromeIncognitoExample`, `capabilities.EdgeInPrivateExample`, `capabilities.FirefoxPrivateExample`, `capabilities.OperaPrivateExample`, `capabilities.AttachToRunningBrowserExample`, `exceptions.NoSuchSessionExample` |
| 2 | `lesson02_locators` | `interview.SearchSuggestionsExample`, `interview.SearchResultLinksExample`, `interview.ActiveElementExample`, `exceptions.NoSuchElementExample`, `webelements.HyperlinkExample` |
| 3 | `lesson03_elements` | `interview.TextUnderlinedExample`, `capabilities.AttachToRunningBrowserExample`, `exceptions.ElementNotVisibleExample`, `exceptions.InvalidElementStateExample`, `exceptions.StaleElementReferenceExample`, `webelements.ButtonExample`, `webelements.CheckBoxExample`, `webelements.TextFieldExample`, `webelements.HyperlinkExample`, `webelements.TooltipTitleAttributeExample` |
| 4 | `lesson04_waits` | `interview.SearchSuggestionsExample`, `interview.SearchResultLinksExample`, `exceptions.StaleElementReferenceExample`, `webelements.AutoCompleteExample`, `webelements.TooltipHoverExample`, `waits.ExplicitWaitAlertIsPresentExample`, `waits.ExplicitWaitInvisibilityOfExample`, `waits.ExplicitWaitPresenceOfElementExample`, `waits.ExplicitWaitTextToBeExample`, `waits.FluentWaitExample`, `waits.FluentWaitFunctionExample`, `waits.FluentWaitPredicateExample`, `waits.ImplicitWaitExample` |
| 5 | `lesson05_actions` | `interview.TextUnderlinedExample`, `interview.WaysToPressEnterExample`, `interview.InputWithoutSendKeysExample`, `actions.MoveToElementExample`, `actions.RightClickExample`, `actions.DragAndDropByOffsetExample`, `actions.ClickAndHoldDropExample`, `actions.DragAndDropExample`, `actions.KeyDownMultiSelectExample`, `actions.SortableListExample`, `robot.RobotMouseClickExample`, `webelements.TooltipHoverExample` |
| 6 | `lesson06_frames` | `actions.DragAndDropByOffsetExample`, `actions.ClickAndHoldDropExample`, `actions.DragAndDropExample`, `actions.KeyDownMultiSelectExample`, `actions.SortableListExample`, `frames.NestedFramesExample`, `frames.FramesByIndexExample`, `exceptions.NoSuchFrameExample` |
| 7 | `lesson07_windows` | `interview.SwitchToNewWindowExample`, `windows.CloseChildWindowsExample`, `windows.SwitchWindowsByIndexExample` |
| 8 | `lesson08_alerts` | `advanced.HttpBasicAuthenticationExample`, `actions.RightClickExample`, `exceptions.UnhandledAlertExample`, `webelements.AlertExample`, `screenshots.AlertScreenshotRobotExample`, `waits.ExplicitWaitAlertIsPresentExample` |
| 9 | `lesson09_javascript` | `interview.HighlightElementExample`, `interview.PrintTitleExample`, `interview.WaysToRefreshExample`, `interview.InputWithoutSendKeysExample`, `advanced.ClipboardCopyPasteExample`, `javascript.SafariCertificateWarningExample`, `javascript.ScrollWithJavaScriptExample`, `robot.RobotScrollExample` |
| 11 | `lesson11_tables` | `interview.ItemsPriceTotalExample`, `tables.WebTableExample`, `tables.TableRowCheckboxExample` |
| 12 | `lesson12_forms` | `interview.WaysToPressEnterExample`, `calendars.DatePickerClickExample`, `calendars.FlightSearchDatePickerExample`, `calendars.DatePickerListExample`, `calendars.DatePickerSendKeysExample`, `calendars.DatePickerXpathExample`, `webelements.AutoCompleteExample`, `webelements.CheckBoxExample`, `webelements.TextFieldExample`, `webelements.SelectDropDownExample`, `webelements.CustomDropDownExample`, `webelements.RadioButtonExample` |
| 13 | `lesson13_files` | `advanced.FileDownloadExample`, `advanced.FileUploadRobotExample`, `advanced.ZipFileExample` |
| 14 | `lesson14_screenshots` | `screenshots.TimestampedScreenshotExample`, `screenshots.CropElementScreenshotExample`, `screenshots.FullPageAShotExample`, `screenshots.WindowScreenshotExample`, `screenshots.AlertScreenshotRobotExample`, `screenshots.ElementScreenshotExample` |
| 15 | `lesson15_cookies` | `cookies.SaveCookiesExample`, `cookies.UseStoredCookiesExample` |
| 17 | `lesson17_page_objects` | `interview.ActiveElementExample` |
| 19 | `lesson19_parallel` | `exceptions.NoSuchSessionExample` |
| 20 | `lesson20_remote_grid` | `exceptions.UnreachableBrowserExample` |


Topics 16 (data-driven) and 18 (BiDi) have no classic program: they are new in the modernized path.
Topic 10 (Shadow DOM) got one in December 2026, `shadowdom.ShadowRootExample`; the other programs added
then are listed in the next section.

## Added for every common control (December 2026)

An audit of the 84 programs against a list of the controls a tester meets (text areas, sliders, React
drop-downs, Shadow DOM, tables in pages, sorting, double-click, keys, infinite scroll, elements that
come and go, web storage, broken images and links, location, notifications) found 14 with no program.
Each now has one, written in the same style: a `main()` program that opens a public practice site with
`-Dclassic.live=true` (the default is a local copy with the same ids, under `site/classic/`), checks what
it teaches with `Classic.check`, and runs in every job above. Sites the repository already used come
first (the-internet, Selenium's own test pages, demoqa); DataTables' own demo page was added because none
of them has a table in pages. The tested versions of the same controls are in topic 26
(`lesson26_more_controls`).

| Program | Topic | Local page (default) / live site | What it shows |
| --- | --- | --- | --- |
| `webelements.TextAreaExample` | 12 | `seleniumdev/web-form.html` / [selenium.dev web form](https://www.selenium.dev/selenium/web/web-form.html) | Several lines with `Keys.ENTER`, `value` versus `getText()`, empty with `Control+A` and with `clear()` |
| `webelements.SliderExample` | 5, 12 | `theinternet/horizontal_slider.html` / [the-internet](https://the-internet.herokuapp.com/horizontal_slider) | A range slider moved with arrow keys, by dragging, and with JavaScript plus its `change` event |
| `webelements.ReactSelectExample` | 12 | `demoqa/select-menu.html` / [demoqa](https://demoqa.com/select-menu) | A react-select drop-down, single and multiple: type, wait for the option, Enter; remove a chip |
| `shadowdom.ShadowRootExample` | 10 | `seleniumdev/shadowRootPage.html`, `theinternet/shadowdom.html` / [selenium.dev](https://www.selenium.dev/selenium/web/shadowRootPage.html), [the-internet](https://the-internet.herokuapp.com/shadowdom) | `getShadowRoot()`, a check box only the shadow root has (a search from the page finds nothing), a slot's text |
| `tables.PaginatedTableExample` | 11 | `datatables/zero_configuration.html` / [DataTables demo](https://datatables.net/examples/core/basic_init/zero_configuration.html) | Walk every page with Next, check the total, sort by a column, search, change the page size |
| `tables.SortableTableExample` | 11 | `theinternet/tables.html` / [the-internet](https://the-internet.herokuapp.com/tables) | Click a header to sort A to Z and back; compare money as numbers, not text |
| `actions.DoubleClickExample` | 5 | `seleniumdev/mouse_interaction.html` / [selenium.dev mouse page](https://www.selenium.dev/selenium/web/mouse_interaction.html) | `doubleClick`, `contextClick`, `moveToElement` and `dragAndDrop`, each answered in a status line |
| `actions.KeyPressesExample` | 5 | `theinternet/key_presses.html` / [the-internet](https://the-internet.herokuapp.com/key_presses) | Special keys one by one, `Keys.chord` for select-all, Shift held with `keyDown`/`keyUp` |
| `javascript.InfiniteScrollExample` | 9 | `theinternet/infinite_scroll.html` / [the-internet](https://the-internet.herokuapp.com/infinite_scroll) | Scroll to the end and wait for the count of blocks to grow, with JavaScript and the Actions wheel |
| `waits.DisappearingElementsExample` | 4 | `theinternet/disappearing_elements.html` / [the-internet](https://the-internet.herokuapp.com/disappearing_elements) | An item that is there on some loads only: `findElements(...).isEmpty()` instead of a caught exception |
| `advanced.WebStorageExample` | 15 | `theinternet/login.html` / [the-internet](https://the-internet.herokuapp.com/login) | Local and session storage with JavaScript: after a reload, in a new tab, `clear()` |
| `advanced.BrokenLinksImagesExample` | 9, 13 | `theinternet/broken_images.html`, `status_codes.html` / [the-internet](https://the-internet.herokuapp.com/broken_images) | Broken pictures (`naturalWidth` 0) and link status codes (200, 301, 404, 500) with `HttpClient` |
| `advanced.GeolocationExample` | 1 | `theinternet/geolocation.html` / [the-internet](https://the-internet.herokuapp.com/geolocation) | A made-up location (Chennai) through `executeCdpCommand`: `Browser.grantPermissions`, `Emulation.setGeolocationOverride` |
| `advanced.NotificationsExample` | 1 | `theinternet/login.html` / [the-internet](https://the-internet.herokuapp.com/login) | Allow or block the notification question with a Chrome preference; `Notification.permission` |

Already covered before this audit, so no new program: alerts, confirm and prompt (`AlertExample`), frames
with a form (`NestedFramesExample`), new windows and tabs, drag and drop, hover menus, right-click,
tooltips, a modal window (`AlertExample`, the-internet's `entry_ad`), date pickers, file upload and
download, HTTP Basic login, cookies, screenshots and dynamic loading. For the local copies, `PracticeSite`
now answers `classic/theinternet/status_codes/<code>` with that status code, the local copy of
the-internet's tables sorts on a header click like the live page, and the local web form got the live
page's text area.

## By package

The old path was `Selenium_Maven/src/main/java/<package>/<Program>.java` on the `laptop-files`
branch; the new one is `src/test/java/io/github/logeshlodi/selenium/classic/<package>/<Program>.java`.

### Interview questions: `interview`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `SearchSuggestionsExample` | 2, 4 | `wikipedia/index.html` / Wikipedia portal | Read the search suggestions and click one | sleep became a wait for the list; Dec 2026: moved from Google (bot check in CI) | verify |
| `HighlightElementExample` | 9 | `wikipedia/index.html` / Wikipedia portal | Flash an element with JavaScript | quit added; Dec 2026: moved from Google (bot check, `btnK` gone) | verify |
| `ItemsPriceTotalExample` | 11 | `letcode/table.html` / LetCode | Sum a price column and compare with the total | quit in finally; Dec 2026: XPath `tfoot//td[2]` (LetCode added a row) | verify |
| `PrintTitleExample` | 9 | `letcode/index.html` / LetCode | Title through `return document.title` | quit added | verify |
| `SearchResultLinksExample` | 2, 4 | `wikipedia/index.html` / Wikipedia portal | Print the result links | sleep became a wait; Dec 2026: moved from Google (bot check) | verify |
| `TextUnderlinedExample` | 3, 5 | `wikipedia/index.html` / Wikipedia portal | `text-decoration` before and after hovering | quit added; Dec 2026: moved from Google; opens the language list first | verify |
| `SwitchToNewWindowExample` | 7 | `autoparts/home.html` / Advance Auto Parts | Switch to a new window and back | `D:\` driver path removed; sleep became `numberOfWindowsToBe` | verify |
| `ActiveElementExample` | 2, 17 | `google/index.html` / Google | Type without locating: `activeElement()` and PageFactory | static field became an instance field with `@FindBy` | verify |
| `WaysToPressEnterExample` | 5, 12 | `google/index.html` / Google | 4 ways to press Enter: `Keys.ENTER`, `\n`, `submit()`, Robot | pick the way with `-Dexec.args=1..4` | verify; Robot way in desktop job |
| `WaysToMaximizeExample` | 1 | `leafground/home.html` / LeafGround | 4 ways to size the window | `==start-maximized` typo fixed and the options passed to the driver | verify |
| `WaysToRefreshExample` | 1, 9 | `leafground/home.html` / LeafGround | 4 ways to refresh: `refresh()`, `get(url)`, JavaScript, Robot F5 | quit in finally | verify; Robot way in desktop job |
| `InputWithoutSendKeysExample` | 9, 5 | `google/index.html` / Google | Enter text without `sendKeys`: JavaScript, and clipboard plus Robot | the Robot way, only a note before, is written out | verify; Robot way in desktop job |

### Advanced examples: `advanced`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `WeatherExtensionExample` | 1 | the `weather-panel` practice extension (no site) | Load an extension and test its popup page | sleeps became waits; Dec 2026: our own Manifest V3 extension, installed over BiDi (Chrome 137+ ignores `.crx` loading) | verify |
| `DictionaryExtensionExample` | 1 | the `word-lookup` practice extension (no site) | Test an extension's popup and options pages | sleep became a wait; Dec 2026: our own Manifest V3 extension, installed over BiDi; checks the second lookup is in Hindi | verify |
| `ClipboardCopyPasteExample` | 9 | `clipboardjs/index.html` / clipboardjs.com | Read the system clipboard after a copy button | copied text passed to `window.open` as an argument | desktop job |
| `FileDownloadExample` | 13 | `seleniumdev/download.html` / selenium.dev downloads | Download and check the file arrived | download folder set to `target/classic/downloads` with a Chrome preference; `C:\Users\...` and the sleep replaced by a `FluentWait`; Dec 2026: moved from LeafGround (page gone) | verify |
| `FileUploadRobotExample` | 13 | `theinternet/upload.html` / the-internet | Choose a file through the OS dialog with Robot | file written under `target/classic/upload` (or `-Dupload.file=`); Dec 2026: moved from LeafGround; chooses the file but does not upload it | desktop job |
| `UntrustedCertificateChromeExample` | 1 | local self-signed HTTPS page / badssl.com | `setAcceptInsecureCerts(true)` in Chrome | quit in finally | verify |
| `UntrustedCertificateEdgeExample` | 1 | local self-signed HTTPS page / badssl.com | The same in Edge | quit in finally | verify |
| `UntrustedCertificateFirefoxExample` | 1 | local self-signed HTTPS page / badssl.com | The same in Firefox, with `false` to show the warning page | `-Dexec.args=true` accepts | verify |
| `HttpBasicAuthenticationExample` | 1, 8 | `/basic_auth` / the-internet.herokuapp.com | Basic authentication: an extension, or Selenium 4's `HasAuthentication` | extension optional (`-Dextension.basicauth=`); the Selenium 4 way added | verify |
| `ZipFileExample` | 13 | none (no browser) | Zip and unzip with Selenium's `Zip` class | works on a folder it creates instead of `Books.zip`; `-Dzip.file=` for your own | verify |

### Date pickers: `calendars`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `DatePickerClickExample` | 12 | `jqueryui/datepicker-multiple.html` / jQuery UI demo | Click through a three-month picker to a date | date is two months ahead instead of 2019; recursion became a loop of at most 12 months; sleeps became waits; Dec 2026: moved from SpiceJet (picker gone); date four months ahead | verify |
| `FlightSearchDatePickerExample` | 12, 9 | `spicejet/flight-search.html` / local page only (SpiceJet's old form is gone) | The laptop's whole flow: type From and To, pick the date in a two-month picker, press Search with JavaScript, check the flights table | restored from the old version in December 2026 (the picker-only `DatePickerClickExample` had dropped the rest); date three months ahead; sleeps became waits | verify |
| `DatePickerListExample` | 12 | `jqueryui/datepicker-default.html` / jQuery UI demo | Pick a day from a list of cells (Firefox) | quit in finally; Dec 2026: moved from the blog to the jQuery UI demo it showed | verify |
| `DatePickerSendKeysExample` | 12 | `guru99/test.html` / Guru99 | Type the date and time | quit in finally | verify |
| `DatePickerXpathExample` | 12 | `jqueryui/datepicker-default.html` / jQuery UI demo | Pick a day with one XPath (Firefox) | quit in finally; Dec 2026: moved from the blog to the jQuery UI demo it showed | verify |

### Cookies: `cookies`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `SaveCookiesExample` | 15 | `guru99/selenium_aut.html` / Guru99 | Log in and save the session's cookies to a file | file is `target/classic/cookies/Cookies.data`; expiry saved exactly | verify |
| `UseStoredCookiesExample` | 15 | `guru99/selenium_aut.html` / Guru99 | Reuse the saved cookies to skip the login | opens the site before adding cookies (needed); reads the real expiry; `new Boolean` removed | verify |

### Browser options (once DesiredCapabilities): `capabilities`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `ChromeIncognitoExample` | 1 | `index.html` / chercher.tech | Chrome `--incognito` | quit added | verify |
| `EdgeInPrivateExample` | 1 | `index.html` / chercher.tech | Edge InPrivate | `InPrivate` became `--inprivate` | verify |
| `FirefoxPrivateExample` | 1 | `index.html` / chercher.tech | Firefox private browsing | `-private-window` became `-private`; profile way explained | verify |
| `OperaPrivateExample` | 1 | `index.html` / chercher.tech | Opera private mode | was fully commented out (OperaDriver is gone); now `ChromeOptions` with Opera's binary from `-Dopera.binary=`; Dec 2026: operadriver from `-Dopera.driver=`, `w3c: true` | Opera job, live job |
| `AttachToRunningBrowserExample` | 1, 3 | `leafground/input.html` / LeafGround input.xhtml | Attach to a running Chrome (`debuggerAddress`) and read capabilities | options now passed to the driver; e-mail is an example address; Dec 2026: LeafGround's new input page, fields found from their headings | verify |

### Mouse and keyboard actions: `actions`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `MoveToElementExample` | 5 | `theinternet/hovers.html` / the-internet | Hover to show a hidden caption and click its link | quit in finally; Dec 2026: moved from Reliance Digital (menu gone) | verify |
| `RightClickExample` | 5, 8 | `theinternet/context_menu.html` / the-internet | Right-click, then the alert | `./drivers` path removed; Dec 2026: moved from play.letcode.in (site gone) | verify |
| `DragAndDropByOffsetExample` | 5, 6 | `jqueryui/draggable.html` / jQuery UI | Drag by an offset | offsets are relative now; position printed before and after | verify |
| `ClickAndHoldDropExample` | 5, 6 | `jqueryui/droppable.html` / jQuery UI | Drag and drop in small steps | quit in finally | verify |
| `DragAndDropExample` | 5, 6 | `jqueryui/droppable.html` / jQuery UI | Drag and drop in one call | extra `release()` removed | verify |
| `KeyDownMultiSelectExample` | 5, 6 | `jqueryui/selectable.html` / jQuery UI | Select several items with Control held | `keyUp` added | verify |
| `SortableListExample` | 5, 6 | `jqueryui/sortable.html` / jQuery UI | Reorder a list | `release()` added | verify |

### Tables: `tables`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `WebTableExample` | 11 | `theinternet/tables.html` / the-internet | Headers, rows, cells; act in a row by text; highest and lowest value | `E:\` driver path removed; Dec 2026: moved from LeafGround (page gone) | verify |
| `TableRowCheckboxExample` | 11 | `letcode/table.html` / LetCode | Count rows and tick a row by last name | quit in finally; Dec 2026: scrolls the box to the middle when an advert covers it | verify |

### Frames: `frames`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `NestedFramesExample` | 6 | `letcode/frame.html` / LetCode | Frame by name, inner frame by element, `parentFrame` | sample names and an example e-mail typed in; Dec 2026: inner frame by element (index 1 was an advert) | verify |
| `FramesByIndexExample` | 6 | `leafground/frame.html` / LeafGround frame.xhtml | Frame by index, nested frames, `defaultContent` | quit in finally; Dec 2026: LeafGround's new frame page (nested frame is now index 2) | verify |

### JavaScript executor: `javascript`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `SafariCertificateWarningExample` | 9 | local self-signed HTTPS page / badssl.com | Click through Safari's certificate warning with JavaScript | stops on systems other than macOS | macOS job (skipped elsewhere: needs Safari) |
| `ScrollWithJavaScriptExample` | 9 | `echoecho/htmlforms11.html` / echoecho.com | 5 ways to scroll with JavaScript | sleeps became a print of `window.scrollY` | verify |

### java.awt.Robot: `robot`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `RobotMouseClickExample` | 5 | `leafground/input.html` / LeafGround input.xhtml | Move and click the real mouse (Firefox) | sleeps became `robot.delay`; quit; Dec 2026: LeafGround's new input page; the program counts the click itself | desktop job |
| `RobotScrollExample` | 9 | `echoecho/htmlforms11.html` / echoecho.com | Scroll with Page Down and Page Up | sleeps became `robot.delay`; position printed | desktop job |

### Selenium exceptions: `exceptions`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `ElementNotVisibleExample` | 3 | `HiddenField.html` / local page | Click a hidden element (now `ElementNotInteractableException`) | page ships in `src/test/resources/classic`; exception caught and named | verify |
| `InvalidElementStateExample` | 3 | `HiddenField.html` / local page | `clear()` on a read-only field | page ships in `src/test/resources/classic` | verify |
| `NoSuchElementExample` | 2 | `google/index.html` / Google | A locator that matches nothing | exception caught and named | verify |
| `NoSuchFrameExample` | 6 | `leafground/frame.html` / LeafGround frame.xhtml | A frame index that does not exist | exception caught and named; Dec 2026: live address updated | verify |
| `NoSuchSessionExample` | 1, 19 | `google/index.html` / Google | Using the driver after `quit()` | exception caught and named | verify |
| `StaleElementReferenceExample` | 3, 4 | `wikipedia/index.html` / Wikipedia portal | An element from a page that was replaced | exception caught and named; Dec 2026: moved from Google (bot check) | verify |
| `UnhandledAlertExample` | 8 | `theinternet/javascript_alerts.html` / the-internet | Clicking while an alert is open | exception caught; alert text printed; Dec 2026: moved from LeafGround (page gone) | verify |
| `UnreachableBrowserExample` | 20 | `google/index.html` / none | A browser that cannot be reached | asks a dead address instead of Internet Explorer (`-Dexec.args=ie` for IE) | verify |

### Web elements: `webelements`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `AlertExample` | 8 | `theinternet/javascript_alerts.html`, `entry_ad.html` / the-internet | Alert, confirm, prompt, multi-line and a modal window in the page | quit in finally; Dec 2026: moved from LeafGround (page gone); waits with `alertIsPresent` | verify |
| `AutoCompleteExample` | 12, 4 | `jqueryui/autocomplete-default.html` / jQuery UI demo | Pick from auto-complete suggestions | wait for the suggestions added; Dec 2026: moved from LeafGround (page gone) | verify |
| `ButtonExample` | 3 | `leafground/button.html` / LeafGround button.xhtml | Click, enabled, position, colour and size of a button | `getRect()` added; Dec 2026: LeafGround's new button page, buttons found from their headings | verify |
| `CheckBoxExample` | 12, 3 | `seleniumdev/web-form.html` / Selenium web form | Tick, read and untick check boxes | quit in finally; Dec 2026: moved from LeafGround (page gone) | verify |
| `TextFieldExample` | 12, 3 | `leafground/input.html` / LeafGround input.xhtml | Type, append, read, clear, enabled | `getAttribute` became `getDomProperty`; example e-mail; Dec 2026: LeafGround's new input page, fields found from their headings | verify |
| `SelectDropDownExample` | 12 | `seleniumdev/web-form.html`, `formPage.html` / Selenium test pages | `Select`: by value, text, index, typing; multi-select | quit in finally; Dec 2026: moved from LeafGround (page gone) | verify |
| `CustomDropDownExample` | 12 | `letcode/dropdowns.html` / LetCode, Semantic UI | `Select`, and a drop-down built from divs | quit in finally | verify |
| `HyperlinkExample` | 2, 3 | `leafground/link.html` / LeafGround link.xhtml | Links: click, `href`, broken link, count | `getAttribute` became `getDomAttribute`; Dec 2026: LeafGround's new link page | verify |
| `RadioButtonExample` | 12 | `seleniumdev/web-form.html` / Selenium web form | Radio buttons and `isSelected` | quit in finally; Dec 2026: moved from LeafGround (page gone); short locators | verify |
| `TooltipHoverExample` | 5, 4 | `demoqa/tool-tips.html` / demoqa | Tooltip by hovering | `close()` became `quit()`; Dec 2026: scrolls to the field and hovers again if adverts moved it | verify |
| `TooltipTitleAttributeExample` | 3 | `jqueryui/tooltip-default.html` / jQuery UI demo | Tooltip from an attribute | `getAttribute` became `getDomAttribute`; Dec 2026: moved from the blog (tooltip gone) | verify |

### Screenshots: `screenshots`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `CropElementScreenshotExample` | 14 | `demoqa/index.html` / demoqa | Element screenshot by cutting it out of a window screenshot (commons-io `FileUtils`) | saved under `target/classic/screenshots` instead of `D:\`; Dec 2026: XPath `//header/a/img` (demoqa renamed `app`) | verify |
| `FullPageAShotExample` | 14 | `demoqa/alerts.html` / demoqa | Full page with AShot | saved under `target/classic/screenshots` | verify |
| `WindowScreenshotExample` | 14 | `demoqa/alerts.html` / demoqa | Window screenshot with `FileHandler` | saved under `target/classic/screenshots` | verify |
| `AlertScreenshotRobotExample` | 14, 8 | `demoqa/alerts.html` / demoqa | Whole screen with Robot while an alert is open | saved under `target/classic/screenshots` | desktop job |
| `ElementScreenshotExample` | 14 | `demoqa/index.html` / demoqa | Element screenshot, Selenium 4 way | cast removed; saved under `target/classic/screenshots`; Dec 2026: XPath `//header/a/img` (demoqa renamed `app`) | verify |
| `TimestampedScreenshotExample` | 14 | `lambdatest/selenium-playground.html` / LambdaTest playground | Screenshot with a time stamp, `FileHandler.copy` (was in the `practiceSelenium` package) | saved under `target/classic/screenshots` instead of `snaps/` | verify |

### Waits: `waits`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `ExplicitWaitAlertIsPresentExample` | 4, 8 | `letcode/waits.html` / LetCode | Wait for an alert | quit in finally | verify |
| `ExplicitWaitInvisibilityOfExample` | 4 | `theinternet/dynamic_controls.html` / the-internet | Wait for a check box to disappear and a text to appear | quit in finally; Dec 2026: moved from LeafGround (page gone) | verify |
| `ExplicitWaitPresenceOfElementExample` | 4 | `theinternet/dynamic_loading/2.html` / the-internet | `textToBe` and `presenceOfElementLocated` | quit in finally; Dec 2026: moved from LeafGround (page gone) | verify |
| `ExplicitWaitTextToBeExample` | 4 | `theinternet/dynamic_controls.html` / the-internet | Wait for a button's text, then use the field it enabled | sleep became `alertIsPresent`; Dec 2026: moved from LeafGround (page gone) | verify |
| `FluentWaitExample` | 4 | `theinternet/login.html` / the-internet | Fluent wait after a login | anonymous class became a lambda; Dec 2026: moved from PHPTravels (login changed) | verify |
| `FluentWaitFunctionExample` | 4 | `theinternet/dynamic_loading/1.html` / the-internet | Fluent wait returning an element | Guava `Function` became `java.util.function.Function`; polls every second; Dec 2026: moved from the blog (timer gone); reads `getText()` | verify |
| `FluentWaitPredicateExample` | 4 | `theinternet/dynamic_loading/1.html` / the-internet | Fluent wait returning true or false | Guava `Predicate` became a `Function<WebDriver, Boolean>`, and the wait now runs; Dec 2026: moved from the blog (timer gone) | verify |
| `ImplicitWaitExample` | 4 | `theinternet/dynamic_loading/2.html` / the-internet | Implicit, page load and script timeouts; `findElement` waits for a late element | 300 s became 30 s; `setScriptTimeout` became `scriptTimeout`; Dec 2026: moved from redBus (search box changed) | verify |

### Windows: `windows`

| Program | Topic | Local page (default) / live site | What it shows | Changed for Selenium 4 / Java 25 | In CI |
| --- | --- | --- | --- | --- | --- |
| `CloseChildWindowsExample` | 7 | `naukri/index.html` / Naukri | Close every pop-up with an Iterator | `D:\` driver path removed | verify |
| `SwitchWindowsByIndexExample` | 7 | `letcode/windows.html` / LetCode | Switch windows by index | wait for the second window added; Dec 2026: live address `/window` (was `/windows`) | verify |
## Also from the laptop

- `seleniumBasics.java`: its two laptop changes went into `lesson01_first_script/FirstScriptExample`, which is the
  modernized `seleniumBasics`: the separator line before the title check is kept, and the driver path
  it commented out is what Selenium Manager already removed.
- `src/test/resources/site/classic/HiddenField.html`: a small page for the two exception examples that
  used a `HiddenField.html` from the laptop's Documents folder.
- `src/test/resources/site/classic/`: the local copies of the practice pages (see "Local by default"),
  with a list at `classic/index.html`.
- `pom.xml`: AShot (for `FullPageAShotExample`) and commons-io (for `CropElementScreenshotExample`)
  are back, in test scope, at their current versions. WebDriverManager and TestNG from the laptop pom
  are not: Selenium Manager replaces WebDriverManager, and this repository runs on JUnit.

## Restored from the old version

In December 2026 every laptop program and the first script were compared, step by step, with what is
on `main` now. One flow had been lost:

| Old program | What was missing | Restored as |
| --- | --- | --- |
| `calendarExamples.handleCalendar_clickDatePicker` | the flight search around the date picker: type the departure and arrival cities, press "Find Flights" with JavaScript, check that `availabilityTable0` shows. Only the picker part had moved to `DatePickerClickExample`, because SpiceJet's form is gone. | `calendars.FlightSearchDatePickerExample` on a local page with the laptop's ids, `site/classic/spicejet/flight-search.html`, run by `ClassicProgramsRunTest` like the others |

Not restored, on purpose: the book PDF and `Books.zip` (a third-party book), the `.crx` extension
files (third-party extensions; Chrome 137+ cannot load them, and `WeatherExtensionExample` and
`DictionaryExtensionExample` use the repository's own extensions instead), the 2021 screenshots,
`snaps/` and `Cookies.data` (run output), the laptop `pom.xml`'s TestNG dependency and its
`testng.xml` entry (no TestNG test or `testng.xml` file existed on the laptop; this repository uses
JUnit 5), and the Maven archetype's `App`/`AppTest` stubs.

## Old and new names

In December 2026 the packages and classes were renamed to the naming convention shared by all the
learning repositories: lowercase topic packages, and PascalCase class names that say what the program
shows and end in `Example` (a `main()` program; JUnit tests end in `Test`). Short variable names such
as `ele`, `s1` or `ck` became names that say what they hold. Nothing else changed: the same steps,
pages, locators and checks. `Selenium_WithoutMaven` uses the same package and class names.

| Laptop package and class | Package and class now (`io.github.logeshlodi.selenium.classic`) |
| --- | --- |
| `dragAndDropExamples.droppableExample_clickAndHold` | `actions.ClickAndHoldDropExample` |
| `dragAndDropExamples.draggableExample_dragAndDropBy` | `actions.DragAndDropByOffsetExample` |
| `dragAndDropExamples.droppableExample_dragAndDrop` | `actions.DragAndDropExample` |
| `dragAndDropExamples.selectableExample_keyDown` | `actions.KeyDownMultiSelectExample` |
| `dragAndDropExamples.Example_moveToElement` | `actions.MoveToElementExample` |
| `dragAndDropExamples.RightClick` | `actions.RightClickExample` |
| `dragAndDropExamples.sortableExample` | `actions.SortableListExample` |
| `advanceSeleniumExamples.clipBoardCopyPasteExamples` | `advanced.ClipboardCopyPasteExample` |
| `advanceSeleniumExamples.ChromeExtDictionary` | `advanced.DictionaryExtensionExample` |
| `advanceSeleniumExamples.fileDownloadExamples` | `advanced.FileDownloadExample` |
| `advanceSeleniumExamples.fileUploadExamples` | `advanced.FileUploadRobotExample` |
| `advanceSeleniumExamples.httpWindowAuthenicationExamples` | `advanced.HttpBasicAuthenticationExample` |
| `advanceSeleniumExamples.handleUntrustedSSL_Chrome` | `advanced.UntrustedCertificateChromeExample` |
| `advanceSeleniumExamples.handleUntrustedSSL_Edge` | `advanced.UntrustedCertificateEdgeExample` |
| `advanceSeleniumExamples.handleUntrustedSSL_Firefox` | `advanced.UntrustedCertificateFirefoxExample` |
| `advanceSeleniumExamples.AutomateWeatherApp` | `advanced.WeatherExtensionExample` |
| `advanceSeleniumExamples.zipFileExamples` | `advanced.ZipFileExample` |
| `calendarExamples.handleCalendar_clickDatePicker` | `calendars.DatePickerClickExample` (the picker) and `calendars.FlightSearchDatePickerExample` (the whole flight-search flow, restored) |
| `calendarExamples.handleCalendar_usingList` | `calendars.DatePickerListExample` |
| `calendarExamples.handleCalendar_usingSendKeys` | `calendars.DatePickerSendKeysExample` |
| `calendarExamples.handleCalendar_usingXpath` | `calendars.DatePickerXpathExample` |
| `desiredCapabilitiesExamples.runInExistingBrowserExamples` | `capabilities.AttachToRunningBrowserExample` |
| `desiredCapabilitiesExamples.chromeIncognitoExamples` | `capabilities.ChromeIncognitoExample` |
| `desiredCapabilitiesExamples.edgeIncognitoExamples` | `capabilities.EdgeInPrivateExample` |
| `desiredCapabilitiesExamples.firefoxIncognitoExamples` | `capabilities.FirefoxPrivateExample` |
| `desiredCapabilitiesExamples.operaIncognitoExamples` | `capabilities.OperaPrivateExample` |
| `cookiesExamples.ReadCookieDetails` | `cookies.SaveCookiesExample` |
| `cookiesExamples.useStoredCookie` | `cookies.UseStoredCookiesExample` |
| `seleniumExceptionsExamples.ElementNotVisibleExample` | `exceptions.ElementNotVisibleExample` |
| `seleniumExceptionsExamples.InvalidElementStateExample` | `exceptions.InvalidElementStateExample` |
| `seleniumExceptionsExamples.NoSuchElementExample` | `exceptions.NoSuchElementExample` |
| `seleniumExceptionsExamples.NoSuchFrameExceptionExample` | `exceptions.NoSuchFrameExample` |
| `seleniumExceptionsExamples.NoSuchSessionExceptionExample` | `exceptions.NoSuchSessionExample` |
| `seleniumExceptionsExamples.StaleElementReferenceExample` | `exceptions.StaleElementReferenceExample` |
| `seleniumExceptionsExamples.UnhandledAlertExample` | `exceptions.UnhandledAlertExample` |
| `seleniumExceptionsExamples.UnreachableBrowserExample` | `exceptions.UnreachableBrowserExample` |
| `framesHandlingExamples.handlingIFrames_TestLeaf` | `frames.FramesByIndexExample` |
| `framesHandlingExamples.handlingIFrames_LetCode` | `frames.NestedFramesExample` |
| `InterviewQuestions.activeElementExamples` | `interview.ActiveElementExample` |
| `InterviewQuestions.HighLight` | `interview.HighlightElementExample` |
| `InterviewQuestions.inputWithoutSendKeysExample` | `interview.InputWithoutSendKeysExample` |
| `InterviewQuestions.ItemsPrice` | `interview.ItemsPriceTotalExample` |
| `InterviewQuestions.PrintTitle` | `interview.PrintTitleExample` |
| `InterviewQuestions.SearchResultLinks` | `interview.SearchResultLinksExample` |
| `InterviewQuestions.GetGoogleSuggestions` | `interview.SearchSuggestionsExample` |
| `InterviewQuestions.UST_AutomationQuestion` | `interview.SwitchToNewWindowExample` |
| `InterviewQuestions.TextUnderlinedOrNot` | `interview.TextUnderlinedExample` |
| `InterviewQuestions.differentWays_Maximize` | `interview.WaysToMaximizeExample` |
| `InterviewQuestions.differentWays_GoogleSearch` | `interview.WaysToPressEnterExample` |
| `InterviewQuestions.differentWays_Refresh` | `interview.WaysToRefreshExample` |
| `javascriptExecutorExamples.handleSSLExamples` | `javascript.SafariCertificateWarningExample` |
| `javascriptExecutorExamples.scrollDownExamples` | `javascript.ScrollWithJavaScriptExample` |
| `robotClassExamples.RobotMouseEvent` | `robot.RobotMouseClickExample` |
| `robotClassExamples.scrollDownExamples_usingRobot` | `robot.RobotScrollExample` |
| `takesScreenShotExamples.takesScreenShotwithAlert_usingRobot` | `screenshots.AlertScreenshotRobotExample` |
| `takesScreenShotExamples.cropParticularElement` | `screenshots.CropElementScreenshotExample` |
| `takesScreenShotExamples.takesparticularElementScreenShot` | `screenshots.ElementScreenshotExample` |
| `takesScreenShotExamples.takesEntireScreen_usingAShot` | `screenshots.FullPageAShotExample` |
| `practiceSelenium.SeleniumScreenShot` | `screenshots.TimestampedScreenshotExample` |
| `takesScreenShotExamples.takesFullScreenShot` | `screenshots.WindowScreenshotExample` |
| `dynamicTablesExamples.dynamicTable_letCode` | `tables.TableRowCheckboxExample` |
| `dynamicTablesExamples.dynamicTable_TestLeaf` | `tables.WebTableExample` |
| `waitConceptExamples.ExplicitWait_alertIsPresent` | `waits.ExplicitWaitAlertIsPresentExample` |
| `waitConceptExamples.ExplicitWait_invisibilityOf` | `waits.ExplicitWaitInvisibilityOfExample` |
| `waitConceptExamples.ExplicitWait_presenceOfElementLocated` | `waits.ExplicitWaitPresenceOfElementExample` |
| `waitConceptExamples.ExplicitWait_textToBe` | `waits.ExplicitWaitTextToBeExample` |
| `waitConceptExamples.FluentWaitExample` | `waits.FluentWaitExample` |
| `waitConceptExamples.Fluent_Wait_Function` | `waits.FluentWaitFunctionExample` |
| `waitConceptExamples.Fluent_Wait_Predicate` | `waits.FluentWaitPredicateExample` |
| `waitConceptExamples.ImplicitWait` | `waits.ImplicitWaitExample` |
| `seleniumWebElementExamples.alertExamples` | `webelements.AlertExample` |
| `seleniumWebElementExamples.autoCompletionExamples` | `webelements.AutoCompleteExample` |
| `seleniumWebElementExamples.buttonExamples` | `webelements.ButtonExample` |
| `seleniumWebElementExamples.checkBoxExample` | `webelements.CheckBoxExample` |
| `seleniumWebElementExamples.handleDropDown_letCode` | `webelements.CustomDropDownExample` |
| `seleniumWebElementExamples.hyperLinkExamples` | `webelements.HyperlinkExample` |
| `seleniumWebElementExamples.radioButtonExampes` | `webelements.RadioButtonExample` |
| `seleniumWebElementExamples.handleDropDown_TestLeaf` | `webelements.SelectDropDownExample` |
| `seleniumWebElementExamples.editFieldsExamples` | `webelements.TextFieldExample` |
| `seleniumWebElementExamples.tooltipExample_usingActionClass` | `webelements.TooltipHoverExample` |
| `seleniumWebElementExamples.tooltipExample_usingTitleAttribute` | `webelements.TooltipTitleAttributeExample` |
| `windowHandlingExamples.windowHandling_LearnAutomation` | `windows.CloseChildWindowsExample` |
| `windowHandlingExamples.windowHandling_letCode` | `windows.SwitchWindowsByIndexExample` |
