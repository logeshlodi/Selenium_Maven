# Changelog

## Unreleased

- Beginner kit, the same layout as in the other learning repositories (January 2027):
  - `docs/learning/`: [start here](docs/learning/start-here.md), a [learning order](docs/learning/README.md)
    with Read, Run, Try and Check for each step, chapters 0 to 5 in plain English with a cricket comparison for
    every idea, a [chapter template](docs/learning/chapter-template.md) and a [glossary](docs/learning/glossary.md);
  - a worked example on a live cricket scoreboard: the practice page `cricket-scoreboard.html`, the test data
    `data/cricket-batters.csv`, and `lesson00_cricket_worked_example` (a strike-rate test without a browser, a
    page object, and browser tests for locators, waits, tables, data and drop-downs). Teams and players are made up;
  - [cheat sheet](docs/cheat-sheet.md), [architecture](docs/architecture.md) with three Mermaid diagrams, and an
    [enhancement plan](docs/enhancement-plan.md).
- CI: new `docs.yml` (links and anchors, Markdown rules, Mermaid diagrams, actionlint) and `security.yml` (CodeQL for
  Java and the workflows, gitleaks on each change's commits, dependency review), and a test summary on every run's page.

- Every common control now has an example (December 2026 coverage audit):
  - new topic 26 `lesson26_more_controls` with the practice pages `more-controls.html`,
    `more-controls-frame.html` and `browser-permissions.html`: a custom drop-down (mouse and keyboard), a
    slider, a date picker, a tooltip, a modal dialog, a message that disappears, an infinite list, a table in
    pages with sorting, a whole form in a frame, broken images and links, local and session storage, and the
    browser's own questions: HTTP Basic login answered through WebDriver BiDi's network module (Chrome, Edge,
    Firefox), a made-up location (DevTools in Chrome and Edge, preferences in Firefox) and notifications allowed
    or blocked;
  - 14 new classic programs on public practice sites (local copies by default): `TextAreaExample`,
    `SliderExample`, `ReactSelectExample` (demoqa), `shadowdom.ShadowRootExample`, `PaginatedTableExample`
    (DataTables' demo), `SortableTableExample`, `DoubleClickExample` (selenium.dev), `KeyPressesExample`,
    `InfiniteScrollExample`, `DisappearingElementsExample`, `WebStorageExample`, `BrokenLinksImagesExample`,
    `GeolocationExample`, `NotificationsExample`. `ClassicProgramsRunTest` now expects 98 programs.
- `docs/selenium-mcp.md`: let an AI assistant drive Selenium through MCP, how to review what it writes, and how to stay
  safe. Topic from the bookmarked angiejones/mcp-selenium, written fresh.
- New topic 25 `lesson25_xpath_css` with the practice page `xpath.html`: XPath axes (following and preceding
  sibling, parent, ancestor, descendant, following), functions (`normalize-space`, `starts-with`, `contains`,
  `count`, `number`, `position`, `last`), indexes with and without brackets, ids that change on every load, a cell
  found by its column header, and the CSS that does the same (`^=`, `$=`, `*=`, `:nth-child`, `:not`, `:has`).
  Topic from the bookmarked LetXPath and Selenium tutorials, written fresh.
- New topics 21 to 24, UI and UX quality and Selenium 4 browser features, with their own practice pages:
  - 21 `lesson21_accessibility`: an axe-core scan (WebJar `org.webjars.npm:axe-core` 4.14.0, injected with
    `executeScript`) that finds five mistakes on `a11y-broken.html` and none on `a11y-fixed.html`, plus keyboard
    order, a visible focus ring and form errors linked with `aria-describedby`;
  - 22 `lesson22_responsive`: phone, tablet and desktop widths (no sideways scrolling, column count, folding menu,
    44 px tap targets, images that keep their shape) and Chrome/Edge mobile emulation;
  - 23 `lesson23_visual`: `ImageDiff` and `VisualBaseline`, element screenshots against a baseline, masking the
    clock, and a diff picture when a CSS change is caught;
  - 24 `lesson24_browser_features`: print to PDF, offline network conditions (Chrome, Edge) and a passkey sign-up
    through a virtual authenticator; a browser without the feature skips the test.
  `PracticeSite` serves `.json` and gives `localhostUrl()` for WebAuthn. Ideas from SeleniumBase, SeleniumHQ/selenium
  and WebDriverManager's examples, credited in `docs/learning-roadmap.md`.
- Restored from the old version (December 2026 audit of the laptop programs and the first script
  against `main`): `calendars.FlightSearchDatePickerExample`, the whole flight-search flow of the laptop's
  `handleCalendar_clickDatePicker` (type From and To, pick the date, press "Find Flights" with JavaScript,
  check the flights table), on a local page with the laptop's ids (`site/classic/spicejet/flight-search.html`).
  `DatePickerClickExample` had kept only the picker part. `ClassicProgramsRunTest` now expects 84 programs.
  What was deliberately not restored, and why, is in `docs/classic-examples.md` ("Restored from the old version").
- Renamed to the naming convention shared by all the learning repositories (nothing a program or test
  does has changed; CI runs the same tests):
  - base package `com.lodi.selenium` is now `io.github.logeshlodi.selenium`; Maven coordinates
    `com.lodi:selenium-maven` are now `io.github.logeshlodi:learn-selenium-java`;
  - topic packages `t01_first_script` … `t20_remote_grid` are now `lesson01_first_script` …
    `lesson20_remote_grid`, and `FirstScript` is `FirstScriptExample`;
  - the classic packages are short lowercase topics (`waitConceptExamples` is `waits`,
    `seleniumWebElementExamples` is `webelements`, ...; `practiceSelenium` joined `screenshots`), and
    the 61 classes with underscores or a lowercase first letter, plus the other classic programs, are
    PascalCase names ending in `Example` (`ExplicitWait_alertIsPresent` is
    `ExplicitWaitAlertIsPresentExample`; `UST_AutomationQuestion`, named after a company, is
    `SwitchToNewWindowExample`). The full old-to-new list is at the end of `docs/classic-examples.md`;
  - unclear variable names (`ele`, `s`, `s1`, `i1`, `ck`, `alt`, `list`, `filesrc`, lambda `d`...) say
    what they hold;
  - docs are lowercase kebab-case (`docs/CLASSIC-EXAMPLES.md` is `docs/classic-examples.md`, ...), and the
    local practice pages for the window exercise moved from `site/classic/ust/` to `site/classic/autoparts/`.

### Interview notes (December 29, 2026)

- Added "How to explain this repo in an interview" to `docs/interview-prep.md`: a two-minute answer, design choices and their trade-offs, one problem solved (the Firefox-only double-click failure), follow-up questions and what to improve next. The README links it.

## Every classic program runs in CI (December 2026)

- `advanced.WeatherExtensionExample` and `advanced.DictionaryExtensionExample` (were `AutomateWeatherApp` and `ChromeExtDictionary`) were skipped everywhere: they needed third-party `.crx` files that
  are not in the repository, and branded Chrome 137+ ignores `--load-extension` (which `addExtensions(crx)` uses).
  They now install two small Manifest V3 extensions written for this repository
  (`src/test/resources/extensions/weather-panel`, `word-lookup`) with `driver.installWebExtension(path)` over
  WebDriver BiDi (`Classic.chromeOptionsForExtensions()`), and run in `verify` on Ubuntu and Windows.
- `capabilities.OperaPrivateExample` takes `-Dopera.driver=` (Opera's operadriver) and sends `w3c: true`. A new blocking job,
  `classic Opera program`, and the weekly live job install Opera from Opera's apt repository with the matching
  operadriver (`.github/scripts/install-opera.sh`) and run it.
- The live job now fails if any program other than the Safari one (which runs in the macOS job) is skipped.
- `advanced.UntrustedCertificateEdgeExample` sets a 30-second page-load timeout and tries once more in a new window, after one
  live run hung on self-signed.badssl.com; `javascript.SafariCertificateWarningExample` waits and retries when safaridriver is still
  closing the first session.
- `interview.SearchSuggestionsExample` waits for Wikipedia's page to load, waits 20 seconds for the suggestions
  and types again once if none show.

## Classic programs on live sites again (December 2026)

- The weekly live run had 40 of the 83 classic programs failing because their pages changed or went
  away. All 40 now work on a live page again, each keeping its lesson:
  - fixed in place on LetCode and demoqa (`ItemsPrice`, `dynamicTable_letCode`,
    `handlingIFrames_LetCode`, `windowHandling_letCode`, `tooltipExample_usingActionClass`,
    `cropParticularElement`, `takesparticularElementScreenShot`), including two ways past adverts
    (scroll to the middle after `ElementClickInterceptedException`, switch frames by element);
  - moved to LeafGround's new `*.xhtml` pages, finding fields from their headings
    (`editFieldsExamples`, `runInExistingBrowserExamples`, `RobotMouseEvent`, `buttonExamples`,
    `hyperLinkExamples`, `handlingIFrames_TestLeaf`);
  - moved to similar practice pages: the-internet.herokuapp.com (alerts, modal window, dynamic
    controls and loading, tables, upload, login, context menu, hovers), Selenium's own test pages on
    selenium.dev (check boxes, radio buttons, drop-downs, downloads), jQuery UI's demos
    (auto-complete, tooltip, the date pickers, including `handleCalendar_usingList` and
    `handleCalendar_usingXpath`, whose blog page stopped showing its date field) and Wikipedia's portal (the Google search
    programs, which hit a bot check in CI).
- `NoSuchFrameExceptionExample` passed live only because its old page had no frames; it now opens
  LeafGround's frame page.
- The local copies under `src/test/resources/site/classic/` follow the new pages (new folders
  `theinternet`, `seleniumdev`, `wikipedia`), and the copies of pages no program opens any more are
  removed. `docs/CLASSIC-EXAMPLES.md` has a "Live sites, checked in December 2026" section and the
  new page for each program; each class's Javadoc says what changed.
- `clipBoardCopyPasteExamples` waits until the clipboard holds the copied text, instead of reading it
  at once (it sometimes read what an earlier program had left there).
- `fileUploadExamples` chooses the file but no longer submits it, so the live run sends nothing to a
  public site.

## Laptop examples verified in CI (December 2026)

- All 83 classic programs now run in CI, not only compile. Each opens a local copy of the page it was
  written for (`src/test/resources/site/classic/<site>/`, same ids and structure) by default and keeps
  its live site behind `-Dclassic.live=true` (or `-Durl=...`); each checks what it teaches with
  `Classic.check` and fails loudly when that does not happen.
- `ClassicProgramsRunTest` (tag `classic`) runs every program's `main()` in the `verify` jobs on Ubuntu
  and Windows and fails if one of the 83 is missing. The 8 Robot and clipboard programs (`@NeedsDesktop`)
  run for real in a new `classic desktop programs` job on a virtual screen (Xvfb).
- New non-blocking jobs: the programs on their live sites (weekly and by hand) and the Safari program on
  macOS. `-Pno-browser` now also leaves out the `classic` tag.
- `PracticeSite` sends a "404 Not Found" page for missing pages, has a `/basic_auth` page (`admin`/`admin`)
  and serves `/classic/downloads/` as attachments. `Classic` adds a local self-signed HTTPS page (the
  stand-in for badssl.com), made at run time with the JDK's `keytool`.
- Fixed on the way: `editFieldsExamples` and `runInExistingBrowserExamples` asked a label whether it was
  enabled (now the field after it); `handleCalendar_usingSendKeys` typed the date in one country's order
  (now the browser's order); `windowHandling_LearnAutomation` relied on Naukri's old pop-ups (now a local
  page that opens two); `useStoredCookie` runs `ReadCookieDetails` first when no cookies are saved.
- `HiddenField.html` moved from `src/test/resources/classic/` to `src/test/resources/site/classic/`.

## Laptop examples brought in (December 2026)

- 83 `main()` programs from the laptop copy (the `laptop-files` branch, old folder
  `Selenium_Maven/src/main/java`) are now in `com.lodi.selenium.classic.<package>`, package and class
  names kept, updated for Selenium 4.55 and Java 25. They are a second way next to the numbered topics,
  compiled by every build and not run by CI. Mapping: `docs/CLASSIC-EXAMPLES.md`; per-topic table in the roadmap.
- `FirstScript` keeps the laptop change to `seleniumBasics` (a separator line before the title check).
- AShot 1.5.4 and commons-io 2.22.0 are back in test scope for two screenshot programs; Gson and
  commons-io are pinned to current versions because AShot asks for old, vulnerable ones.
- `-Dexec.mainClass=...` now really changes the program `exec:java` runs (the main class is a property,
  not plugin configuration, which the command line could not override).
- `.gitignore` covers the laptop-only files: browser extensions, saved cookies, run screenshots, e-books,
  Copilot memory.

## Project folder flattened (December 2026)

- The project files moved from the `Selenium_Maven/` subfolder to the repository root, so a clone opens
  straight into the project. CI, Dependabot, ignore rules and docs now use root paths.

## 2026-12 modernization

### Foundation (pull request 2)
- Java 1.8 to Java 25, Maven wrapper (Maven 3.10.3), enforcer, `-Xlint:all`.
- Selenium 4.19.1 to 4.55.0; JUnit 6.1.3, AssertJ and SLF4J added.
- WebDriverManager, AShot and commons-io removed: unused, and Selenium Manager replaces WebDriverManager.
- Coordinates `Selenium:Selenium-Maven` to `com.lodi:selenium-maven`; package `Selenium_Maven` to `com.lodi.selenium`.
- `seleniumBasics` became `t01_first_script.FirstScript`: no `E:\` driver path, `quit()` in `finally`, no `System.exit`; plus `FirstScriptTest`.
- Browser factory, settings, `BrowserExtension` and local practice site in `support`.
- Archetype leftovers and Eclipse metadata removed; CI on Ubuntu and Windows with Chrome, Firefox and Edge; grouped Dependabot.

### Learning path (pull request 3)
- Topics 2 to 20: locators, element state, waits, actions, frames, windows, alerts, JavaScript, Shadow DOM,
  tables, forms, files, screenshots, cookies, data-driven tests, page objects, WebDriver BiDi, parallel runs, Selenium Grid.
- 19 practice pages served on 127.0.0.1; `docker-compose.yml` for a local Grid; CI job with a Grid service container.

### Documentation (pull request 4)
- README, learning roadmap with a Selenium 3 to 4 table, interview preparation, enterprise notes,
  setup and troubleshooting guide, modernization and validation report, contributing guide, security policy,
  issue and pull request templates, CODEOWNERS.
- MIT licence (`LICENSE`).
