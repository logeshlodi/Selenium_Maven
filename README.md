# Selenium with Maven: from the first script to an enterprise setup

[![CI](https://github.com/logeshlodi/learn-selenium-java/actions/workflows/ci.yml/badge.svg)](https://github.com/logeshlodi/learn-selenium-java/actions/workflows/ci.yml)
![Java 25](https://img.shields.io/badge/Java-25-007396)
![Selenium 4.55](https://img.shields.io/badge/Selenium-4.55-43B02A)
![JUnit 6.1](https://img.shields.io/badge/JUnit-6.1-25A162)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A learning repository for **Selenium WebDriver** in Java, built and run with **Maven**.
It walks through **26 numbered topics**, from a first `main()` script to locators, waits, frames,
Shadow DOM, page objects, WebDriver BiDi, parallel runs, a Selenium Grid in Docker, and UI/UX quality:
accessibility, responsive layouts, visual checks and Selenium 4 browser features, and the
less common controls (custom drop-downs, sliders, date pickers, modals, paging, web storage, location).
Every example is a JUnit test that runs against practice pages shipped in the repository,
so `./mvnw verify` proves the whole guide still works on Chrome, Firefox and Edge.
Next to the tests, 98 `main()` programs (83 from the laptop copy, one flow restored from the old version, 14 added for
the controls they did not cover) show **more ways** to do the same topics. They run in
CI too, on local copies of the practice sites they were written for, and on the live sites with
`-Dclassic.live=true` ([docs/classic-examples.md](docs/classic-examples.md)).

## New here? Start with the beginner kit

Never tested software, or never written Java? Go to **[Start here](docs/learning/start-here.md)**. It
picks a path for you (school student, fresher, manual tester, automation engineer) and tells you what
to skip for now.

| You want | Read |
| --- | --- |
| The order to learn in, step by step | [Learning order](docs/learning/README.md): Read, Run, Try and Check for each step |
| Your first real test, explained slowly | [Worked example: a live cricket scoreboard](docs/learning/worked-example-cricket.md) |
| Plain-English chapters with cricket comparisons | [Chapter 0: start from zero](docs/learning/00-start-from-zero.md) to [Chapter 5](docs/learning/05-ui-and-ux-quality.md) |
| Commands and code on one page | [Cheat sheet](docs/cheat-sheet.md) |
| Any word you do not know | [Glossary](docs/learning/glossary.md) |
| How the parts fit together | [Architecture](docs/architecture.md): three diagrams |
| What to improve next | [Enhancement plan](docs/enhancement-plan.md) |

## Learning objectives

- Start a browser the modern way: Selenium Manager, options classes, headless or visible, any browser.
- Find elements with the right locator, and read their state correctly (attributes versus properties).
- Write stable tests: explicit waits instead of sleeps, one browser per test, screenshots on failure.
- Handle the hard parts: actions, frames, windows, alerts, JavaScript, Shadow DOM, tables, forms, files, cookies.
- Structure a framework: data-driven tests, Page Objects and Page Components, configuration, parallel runs.
- Check UI and UX quality: accessibility (axe-core and the keyboard), responsive layouts, visual baselines.
- Use Selenium 4 browser features: print to PDF, offline network conditions, passkeys with a virtual authenticator.
- Run on a Selenium Grid or in CI, and answer the Selenium questions asked in QA and SDET interviews.

## Technology stack

| Part | Version | Why |
| --- | --- | --- |
| Java | 25 (LTS) | enforced by the build |
| Maven | 3.10.3 via `./mvnw` | the wrapper downloads it; no Maven install needed |
| Selenium | 4.55.0 | WebDriver, BiDi, relative locators; Selenium Manager finds the drivers |
| JUnit | 6.1.3 (Jupiter) | runs the examples as tests; parameterized and parallel tests |
| AssertJ | 3.27.7 | fluent and soft assertions |
| axe-core (WebJar) | 4.14.0 | accessibility rules injected into the page (topic 21) |
| SLF4J | 2.0.20 | logging from tests and the extension |
| Surefire, Surefire report | 3.7.0 | test runs and the HTML report |
| AShot, commons-io | 1.5.4, 2.22.0 | only for two classic screenshot programs (`classic.screenshots`) |

## Architecture

Diagrams of the parts, of one test run and of CI are in [docs/architecture.md](docs/architecture.md).
The folders:

```
learn-selenium-java/
├── pom.xml                      dependencies, plugins, profiles (smoke, no-browser)
├── mvnw, mvnw.cmd, .mvn/        Maven wrapper
├── docker-compose.yml           local Selenium Grid: hub, Chrome and Firefox nodes (topic 20)
└── src/test
    ├── java/io/github/logeshlodi/selenium
    │   ├── support/                  Browser factory, Settings, BrowserExtension, @BrowserTest, PracticeSite
    │   ├── lesson01_first_script/    the original script as a main() program and as a test
    │   ├── lesson02_locators … lesson16_data_driven
    │   ├── lesson17_page_objects/    pages/ (page objects), components/ (NavBar)
    │   ├── lesson18_bidi … lesson19_parallel
    │   ├── lesson20_remote_grid/     RemoteWebDriver on a Grid
    │   ├── lesson21_accessibility/   axe-core scan, keyboard order, focus, form errors
    │   ├── lesson22_responsive/      layouts at phone, tablet and desktop widths, mobile emulation
    │   ├── lesson23_visual/          ImageDiff and VisualBaseline: screenshots against a baseline
    │   ├── lesson24_browser_features/ print to PDF, offline network, passkeys
    │   ├── lesson25_xpath_css/       XPath axes and functions, CSS in depth
    │   ├── lesson26_more_controls/   custom drop-down, slider, date picker, tooltip, modal, paging, storage,
    │   │                             HTTP login, location, notifications
    │   └── classic/                  earlier main() programs, one topic package each (waits, frames...):
    │                                 more ways per topic, run by ClassicProgramsRunTest
    └── resources
        ├── junit-platform.properties    parallel, timeout and temp dir settings
        ├── simplelogger.properties      log format
        ├── data/logins.csv              test data for topic 16
        └── site/                        practice pages, served on 127.0.0.1 during the run
            └── classic/                 local copies of the pages the classic programs were written for
```

The `support` package is the small framework every test uses. `@BrowserTest` on a class adds the
`BrowserExtension`, which hands each test its own `WebDriver` and the `PracticeSite` as parameters,
saves a screenshot when a test fails and always quits the browser. `Browser` is a factory that reads
`-Dbrowser` and `-Dheadless`. There is no base test class to extend.

The practice pages are served by the JDK's own HTTP server on a free local port. Public demo sites
go offline, change their HTML or block bots; pages that ship with the tests behave the same
everywhere. Only topic 1's program (by default) and topic 20 open a public page: Selenium's own test form.
The classic programs open local copies of their public practice sites by default (`site/classic/`), so CI
runs all of them; `-Dclassic.live=true` opens the public sites instead, which a weekly, non-blocking job does.

## Learning roadmap

| # | Topic | Start with |
| --- | --- | --- |
| 0 | Worked example: a live cricket scoreboard, tested step by step ([guide](docs/learning/worked-example-cricket.md)) | `lesson00_cricket_worked_example/CricketScoreboardTest` |
| 1 | First script: open, read title, URL and source, quit | `lesson01_first_script/FirstScriptExample` |
| 2 | Locators, including relative locators | `lesson02_locators/LocatorsTest` |
| 3 | Element state and assertions, soft assertions | `lesson03_elements` |
| 4 | Waits: explicit, fluent, implicit | `lesson04_waits` |
| 5 | Mouse and keyboard actions | `lesson05_actions` |
| 6 | Frames | `lesson06_frames` |
| 7 | Windows and tabs | `lesson07_windows` |
| 8 | Alerts | `lesson08_alerts` |
| 9 | JavaScript executor and scrolling | `lesson09_javascript` |
| 10 | Shadow DOM | `lesson10_shadow_dom` |
| 11 | Tables | `lesson11_tables` |
| 12 | Forms and drop-downs | `lesson12_forms` |
| 13 | File upload and download | `lesson13_files` |
| 14 | Screenshots | `lesson14_screenshots` |
| 15 | Cookies | `lesson15_cookies` |
| 16 | Data-driven tests | `lesson16_data_driven` |
| 17 | Page Object Model and components | `lesson17_page_objects/PageObjectsTest` |
| 18 | WebDriver BiDi: console and JavaScript errors | `lesson18_bidi` |
| 19 | Parallel execution | `lesson19_parallel` |
| 20 | Selenium Grid and Docker | `lesson20_remote_grid` |
| 21 | Accessibility: axe-core, keyboard, focus, form errors | `lesson21_accessibility/AccessibilityTest` |
| 22 | Responsive layout at three widths, mobile emulation | `lesson22_responsive/ResponsiveLayoutTest` |
| 23 | Visual checks against a baseline | `lesson23_visual/VisualCheckTest` |
| 24 | Browser features: print to PDF, offline, passkeys | `lesson24_browser_features/BrowserFeaturesTest` |
| 25 | XPath and CSS in depth: axes, functions, indexes, dynamic ids, `:has()`, a cell by its column header | `lesson25_xpath_css/XPathAndCssTest` |
| 26 | More controls: custom drop-down, slider, date picker, tooltip, modal, a message that disappears, infinite list, table in pages, form in a frame, broken images and links, web storage, HTTP login (BiDi), location, notifications | `lesson26_more_controls/MoreControlsTest`, `BrowserPermissionsTest` |
| 27 | Network and console checks with WebDriver BiDi: record traffic, find failed calls, mock and block requests, fail on console errors | `lesson27_bidi_network/BiDiNetworkTest`, `ConsoleChecksTest`, [docs/bidi-network-console.md](docs/bidi-network-console.md) |

Details, the Selenium 3 to 4 table and what to learn next: [docs/learning-roadmap.md](docs/learning-roadmap.md).
More ways for each topic, from the earlier `main()` programs (different ways to refresh, maximize,
search, scroll, pick a date, take a screenshot, wait...): [docs/classic-examples.md](docs/classic-examples.md).

## Prerequisites

- **JDK 25** (for example Eclipse Temurin). `java -version` should print 25. No Maven install needed.
- **Chrome**, **Firefox** or **Edge**. No driver downloads: Selenium Manager does it on the first run.
- **Docker**, only for a local Grid (topic 20).

## Running

All commands run in the `learn-selenium-java` folder. On Windows use `mvnw.cmd` instead of `./mvnw`.

| What | Command |
| --- | --- |
| The first script as a program, browser visible | `./mvnw -q test-compile exec:java -Dheadless=false` |
| The first script on another page | `./mvnw -q test-compile exec:java -Dexec.args="https://www.selenium.dev/selenium/web/web-form.html 'Web form'"` |
| A classic program | `./mvnw -q test-compile exec:java -Dexec.mainClass=io.github.logeshlodi.selenium.classic.waits.ImplicitWaitExample` |
| Everything | `./mvnw verify` |
| Compile and run only the tests that need no browser | `./mvnw verify -Pno-browser` |
| One topic | `./mvnw test -Dtest='io.github.logeshlodi.selenium.lesson04_waits.**'` |
| One class or method | `./mvnw test -Dtest=WaitsTest` or `-Dtest=WaitsTest#fluentWait` |
| Smoke tests only | `./mvnw test -Psmoke` |
| Firefox, visible | `./mvnw test -Dbrowser=firefox -Dheadless=false` |
| Edge | `./mvnw test -Dbrowser=edge` |
| Everything in parallel | `./mvnw test -Djunit.jupiter.execution.parallel.mode.default=concurrent` |
| Re-run a failed test up to twice | `./mvnw test -Dsurefire.rerunFailingTestsCount=2` |
| On a Selenium Grid | `docker compose up -d` then `SELENIUM_REMOTE_URL=http://localhost:4444 ./mvnw test -Dgroups=remote` |

## Reports

| Report | Command | Open |
| --- | --- | --- |
| Surefire XML and text (CI tools read these) | `./mvnw test` | `target/surefire-reports/` |
| HTML test report | `./mvnw verify surefire-report:report-only` | `target/reports/surefire.html` |
| Screenshots of failed tests, and topic 14's screenshots | automatic | `target/screenshots/` |

## Configuration

| Setting | System property | Environment variable | Default |
| --- | --- | --- | --- |
| Browser (chrome, firefox, edge) | `-Dbrowser=` | `BROWSER` | `chrome` |
| Headless | `-Dheadless=` | `HEADLESS` | `true` (the topic 1 program: `false`) |
| Selenium Grid address | `-Dselenium.remote.url=` | `SELENIUM_REMOTE_URL` | none: Grid tests are skipped |
| JUnit Platform settings | `-Djunit.jupiter...` | | `src/test/resources/junit-platform.properties` |

A system property beats an environment variable, so a one-off command can override a CI setting.
No passwords or keys live in the code; a cloud Grid's key belongs in a CI secret.

## IDE setup

- **IntelliJ IDEA**: File > Open > `pom.xml` > Open as Project. Set the project SDK to 25.
  Run any test with the green arrow; add `-Dheadless=false` in the run configuration to watch the browser.
- **Eclipse**: File > Import > Maven > Existing Maven Projects > `learn-selenium-java`. Needs a JDK 25 under
  Preferences > Java > Installed JREs. Right-click a class > Run As > JUnit Test.
- **VS Code**: install the "Extension Pack for Java" (recommended in `.vscode/extensions.json`), open the
  `learn-selenium-java` folder, and use the Testing view.

More, including common errors: [docs/setup-and-troubleshooting.md](docs/setup-and-troubleshooting.md).

## CI/CD

[`.github/workflows/ci.yml`](.github/workflows/ci.yml) runs on every push and pull request:

- `verify` on Ubuntu and Windows: every test on headless Chrome, then the topic 1 program, reports uploaded.
- `browser tests`: the ui tests again on Firefox (Ubuntu) and Edge (Windows).
- `remote tests`: a `selenium/standalone-chrome` container acts as the Grid, and the job fails if the Grid test was skipped.
- `classic desktop programs` and `classic Opera program`: the Robot/clipboard programs on a virtual screen, and the
  Opera program on Opera with its operadriver (the job installs both). Weekly and by hand, two more jobs run all 98
  classic programs on their live sites and the Safari one on macOS (see [docs/classic-examples.md](docs/classic-examples.md)).

[`docs.yml`](.github/workflows/docs.yml) checks the documentation: relative links and anchors, Markdown
rules, every Mermaid diagram and the workflow files. [`security.yml`](.github/workflows/security.yml)
runs CodeQL on the Java code and the workflows, scans the commits of each change for secrets, and reviews new
dependencies on pull requests. Every test job writes a short summary (passed, failed, skipped) on the run's page.

Dependabot proposes Maven and GitHub Actions updates weekly, grouped (Selenium, JUnit, test libraries, plugins).

## Best practices this repository follows

- Selenium Manager instead of driver paths or WebDriverManager; options classes instead of `DesiredCapabilities`.
- Explicit waits, never `Thread.sleep`; no mixing of implicit and explicit waits.
- One browser per test, always quit, screenshot on failure; tests share nothing, so they can run in parallel.
- Locators live in page objects; ids and `data-testid` attributes over long XPath; no absolute XPath.
- `getDomAttribute` and `getDomProperty` instead of the deprecated `getAttribute`.
- Configuration from system properties and environment variables, never hard-coded URLs or keys.
- Skip with a reason (an assumption) rather than fail when an environment such as a Grid is missing.

## Interview preparation

[docs/interview-prep.md](docs/interview-prep.md) has beginner, intermediate and advanced questions,
enterprise scenarios, common mistakes and trade-offs for every topic, each linked to the code that answers it.
It opens with [how to explain this repo in an interview](docs/interview-prep.md#how-to-explain-this-repo-in-an-interview): a two-minute answer, design choices, one problem solved, follow-up questions and improvements.
[docs/selenium-mcp.md](docs/selenium-mcp.md) shows how an AI assistant can use Selenium, and how to review its work.
[docs/enterprise-notes.md](docs/enterprise-notes.md) explains why enterprises use each approach and when not to.

## Modernization

This repository started in 2021 as a Maven quickstart with one Selenium `main()` script.
[docs/modernization-report.md](docs/modernization-report.md) is the validation report: scores,
file-by-file changes, dependencies, compatibility, risks and future work. [CHANGELOG.md](CHANGELOG.md) lists the changes.

## Related repositories

- `Selenium_WithoutMaven`: the same starting point without a build tool, with jars in a folder. Compare
  how much setup Maven removes.
- `JUnit_Maven`: JUnit itself in depth (lifecycle, extensions, suites, migration from JUnit 4).
- `TestNG_Maven`: the same kind of browser tests with TestNG, data providers and TestNG reports.

## Future enhancements

- Allure reports with screenshots attached to the failed step.
- A cloud Grid example (BrowserStack, Sauce Labs or LambdaTest) driven only by CI secrets.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## License

Released under the [MIT License](LICENSE).
