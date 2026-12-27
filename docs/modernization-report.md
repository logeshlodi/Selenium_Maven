# Modernization and validation report

Repository: `logeshlodi/Selenium_Maven`. Modernized in December 2026 in three pull requests
(#2 foundation, #3 learning path, #4 documentation). This report follows the structure of the modernization brief.

## Executive summary

| Area | Before | After | Notes |
| --- | --- | --- | --- |
| **Overall score** | **22/100** | **90/100** | |
| Learning quality | 2/10 | 9/10 | One script before; now 20 topics in learning order, each explained in Javadoc |
| Enterprise readiness | 1/10 | 8/10 | Factory, settings, extension, page objects, Grid, CI on three browsers |
| Interview readiness | 1/10 | 9/10 | Interview guide with beginner to advanced questions linked to code |
| Code quality | 3/10 | 9/10 | Java conventions, `-Xlint:all` clean, no dead code, no hard-coded paths |
| Maintainability | 3/10 | 9/10 | Local practice site, wrapper, Dependabot, no IDE files |
| Documentation | 0/10 | 9/10 | README plus five guides |

What keeps it from 100: the browser tests could not be run in the modernization sandbox (no browser
there), so they are validated by GitHub Actions only; and reporting is the plain Surefire HTML report
(Allure is listed under future improvements).

## Validation results

| Check | Result |
| --- | --- |
| Compiles with `-Xlint:all` | Yes, no warnings in the code |
| `./mvnw verify` on Ubuntu, headless Chrome | 82 tests, 0 failures, 1 skipped (the Grid test, by design) |
| `./mvnw verify` on Windows, headless Chrome | 82 tests, 0 failures, 1 skipped (the Grid test); topic 1 program passed |
| ui tests on Firefox (Ubuntu) | 75 tests, 0 failures |
| ui tests on Edge (Windows) | 75 tests, 0 failures |
| Grid test against `selenium/standalone-chrome` | 1 test, 0 failures, not skipped |
| Topic 1 program against selenium.dev | "Test Passed!" |
| `./mvnw verify -Pno-browser` (sandbox, Java 21 override) | 6 tests, 0 failures |

What was found and fixed during validation: the Actions wheel example (`scrollToElement`) failed on
Firefox with `MoveTargetOutOfBoundsException` and finished after `perform()` returned on Chrome; it now
scrolls by amount and waits. The double-click test failed on Firefox only: Firefox moves the pointer in
steps, so on its way to the button it crossed the hover menu above it, the submenu opened and covered
the button, and the double click landed on a menu item (found with an event log on a debug run). The
menu is now the last element on the page, and the page's comment explains the lesson.

## File-by-file review

| File | Purpose | Problems found | Change | Reason | Impact / breaking |
| --- | --- | --- | --- | --- | --- |
| `pom.xml` | Build | Java 1.8, Selenium 4.19.1, three unused libraries, archetype plugin block, FIXME URL | Rewritten: Java 25, Selenium 4.55.0, JUnit 6, AssertJ, SLF4J, enforcer, Surefire 3.7.0, exec plugin, profiles | Current versions; only what the code uses | Needs JDK 25; coordinates now `io.github.logeshlodi:learn-selenium-java` (was `com.lodi:selenium-maven`) |
| `seleniumBasics.java` | First script | Driver path on `E:\`, `RemoteWebDriver` type, no `finally`, `System.exit(0)`, full page source printed, lowercase class name | Moved to `lesson01_first_script/FirstScriptExample`, same steps, Selenium Manager, `quit()` in `finally`, URL and title as arguments | Runs anywhere; keeps the original lesson | Package and class name changed |
| `App.java` | Archetype hello world | No content | Removed | Not part of the lesson | none |
| `AppTest.java` | Empty class | No tests | Removed; `FirstScriptTest` and `BrowserFactoryTest` added | Real tests | none |
| `.project`, `.classpath`, `.settings/*` | Eclipse metadata | Java 1.8 container, machine specific | Removed, ignored | IDEs generate them from the pom | Re-import the Maven project |
| `Selenium_Maven/.gitignore` | Ignore rules | Only `/target/` | Replaced by a root `.gitignore` | Covers IDE and OS files | none |
| new `mvnw`, `.mvn/` | Maven wrapper | | Added | Same Maven everywhere | none |
| new `support/*` | Framework | | Browser factory, settings, extension, practice site | Shared by every topic | none |
| new `lesson02_*` … `lesson20_*` | Learning path | | 19 topic packages | The progression in the brief | none |
| new `src/test/resources/site/*` | Practice pages | | 19 pages, 2 download files | Replace dead or volatile demo sites | none |
| new `docker-compose.yml` | Local Grid | | Hub, Chrome and Firefox nodes | Topic 20 | none |
| new `.github/workflows/ci.yml` | CI | No CI | Ubuntu and Windows, Chrome, Firefox, Edge, Grid job | Every push proves the guide works | none |
| new `.github/dependabot.yml` | Updates | Dependabot ran with defaults (one past PR) | Grouped weekly Maven and Actions updates | Fewer, clearer update PRs | none |
| new `.gitattributes`, `.editorconfig` | Consistency | | LF endings (CRLF for `.cmd`), indentation | Same files on Windows and Linux | none |
| new README, `docs/*`, community files | Documentation | No README | Added | Learning and interview guide | none |
| new `LICENSE` | Licence | No licence, so others could not legally reuse the examples | MIT | Same licence as your other learning repositories | none |

## Dependency report

| Dependency | Before | After | Note |
| --- | --- | --- | --- |
| selenium-java | 4.19.1 | 4.55.0 | Latest stable |
| webdrivermanager | 6.1.0 | removed | Unused; Selenium Manager does the job |
| ashot | 1.5.4 | removed, later back in test scope | Unused and unmaintained; Selenium takes element screenshots, Firefox and CDP take full pages. Back for one classic program (see classic-examples.md) |
| commons-io | 2.16.1 | removed, later back in test scope (2.22.0) | Unused; `java.nio.file.Files` covers file copies. Back for one classic program (see classic-examples.md) |
| junit-jupiter (via junit-bom) | none | 6.1.3 | Runs the examples |
| assertj-core | none | 3.27.7 | Fluent and soft assertions |
| slf4j-api, slf4j-simple | none | 2.0.20 | Logging |
| Maven plugins | archetype set (compiler 3.13.0, surefire 3.2.5, ...) | compiler 3.16.0, surefire 3.7.0, enforcer 3.7.0, jar 3.5.1, exec 3.8.0, surefire-report 3.7.0 | Current |

Deprecated APIs avoided: `WebElement.getAttribute` (use `getDomAttribute`/`getDomProperty`), `DesiredCapabilities`,
`WebDriverWait(driver, long)`, `--headless` (old headless mode).

Recommended libraries for later: Allure (reports), REST Assured (API setup), axe-core Selenium (accessibility).

## Code quality report

- **Duplicate code:** browser start-up lives in one factory; the only repeated code is a few lines of
  set-up per test class, kept on purpose so each topic reads alone.
- **Complexity:** every test method is short and does one thing; the longest class is the form test.
- **Naming:** packages `io.github.logeshlodi.selenium.tNN_topic`, classes in PascalCase, test names in `@DisplayName` sentences.
- **Test quality:** every example asserts its outcome; no `assertTrue(true)`, no sleeps, no order between tests.
- **Coverage:** all code is test code, so line coverage is not meaningful here; every page element used by a lesson is asserted.

## Compatibility report

| Item | Supported |
| --- | --- |
| Java | 25 (enforced). The code also compiles on Java 21 with `-Djava.version=21`. |
| Maven | 3.10.3 through the wrapper; 3.9+ accepted |
| Gradle, Node | not used |
| Browsers | Chrome, Firefox, Edge (current versions; tested in CI). Safari: the factory does not include it |
| Operating systems | Linux and Windows tested in CI; macOS expected to work (use `Keys.COMMAND` for shortcuts) |
| Grid | Selenium Grid 4 (Docker images `selenium/hub`, `selenium/node-*`, `selenium/standalone-*`) |

## Risk report

- **High:** none.
- **Medium:** WebDriver BiDi APIs (topic 18) are still evolving between Selenium releases; Dependabot updates may need small changes there.
- **Medium:** the topic 1 program and topic 20 use selenium.dev's test page; if it moves, pass another URL.
- **Low:** browser updates can change small behaviours (as with Firefox's double click); CI on three browsers catches them.
- **Low:** the harmless Maven warning about `target/classes` (no main code) may confuse a learner; it is explained in the troubleshooting guide.

## Future improvements

**High priority**
- None blocking.

**Medium priority**
- Allure reports with screenshots attached to failed steps.
- BiDi network interception (`Network` module) once stable in every browser.

**Nice to have**
- A cloud Grid job driven only by CI secrets.
- Visual comparison and accessibility checks (axe-core).
- The same login flow in TestNG, linked to the `TestNG_Maven` repository.

## Migration notes

1. Install JDK 25 and use `./mvnw` (or `mvnw.cmd`).
2. Re-import the project in your IDE from `pom.xml`; the Eclipse files are gone.
3. The old `Selenium_Maven.seleniumBasics` is now `io.github.logeshlodi.selenium.lesson01_first_script.FirstScriptExample`.
4. No driver downloads or `webdriver.chrome.driver` settings are needed any more; remove old drivers from your `PATH` if Chrome reports a version mismatch.
