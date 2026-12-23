# Changelog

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
