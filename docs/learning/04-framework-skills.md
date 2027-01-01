# Chapter 4: framework skills (topics 16 to 20)

## About this chapter

- **Read time:** 30 minutes
- **Level:** Beginner to intermediate
- **You need first:** [Chapter 3](03-real-pages.md)
- **By the end you can:** drive tests from data, write page objects, listen to the browser, and run tests in parallel and on a Grid

## The big picture

A framework is the structure around your tests, so that 500 tests stay as easy to change as 5.

```mermaid
flowchart TB
  D[Test data<br/>CSV files, topic 16] --> T[Tests<br/>say what to check]
  T --> PO[Page objects<br/>topic 17: know the locators]
  PO --> WD[WebDriver]
  WD -->|local| B[Browser on your machine]
  WD -->|remote, topic 20| G[Selenium Grid: hub and nodes]
  T -.->|many at once, topic 19| P[Parallel runs]
  WD -->|BiDi, topic 18| L[Console logs and errors back to the test]
```

## Idea: data-driven tests (topic 16)

### What it is

One test method runs once for every row of data. JUnit reads the rows from a CSV file
(`@CsvFileSource`) or from Java code (`@MethodSource`).

### Why we need it

Ten login cases should not be ten copies of the same test. One method, ten rows, ten lines in the report.

### Cricket comparison

A bowling machine set with a list of deliveries: yorker, bouncer, slower ball, wide outside off.
Same batter, same net, one delivery after another from the list.

### In this repository

[`DataDrivenLoginTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson16_data_driven/DataDrivenLoginTest.java)
reads [`logins.csv`](../../src/test/resources/data/logins.csv). The
[worked example](worked-example-cricket.md#step-1-test-the-arithmetic-without-a-browser) uses
[`cricket-batters.csv`](../../src/test/resources/data/cricket-batters.csv) for two tests at once.

### Common mistake

Putting real passwords in the CSV file. Test data files are public. Real secrets come from
environment variables or the CI secret store.

## Idea: page objects (topic 17)

### What it is

One class per page. It holds that page's locators and offers methods in the page's own words:
`loginAs(user, password)`, `bowlNextBall()`. Tests call the methods and never see a locator.

### Why we need it

When a page changes, one class changes. Without page objects the same locator is copied into fifty
tests, and all fifty break together.

### Cricket comparison

The captain does not explain to each fielder how to catch. He says "go to slip". How to stand at
slip is the fielder's job. A page object is the fielder who knows his position; the test is the
captain who only names it.

### In this repository

[`lesson17_page_objects`](../../src/test/java/io/github/logeshlodi/selenium/lesson17_page_objects):
[`LoginPage`](../../src/test/java/io/github/logeshlodi/selenium/lesson17_page_objects/pages/LoginPage.java)
returns a [`SecureAreaPage`](../../src/test/java/io/github/logeshlodi/selenium/lesson17_page_objects/pages/SecureAreaPage.java)
when the login works, so calls chain. [`NavBar`](../../src/test/java/io/github/logeshlodi/selenium/lesson17_page_objects/components/NavBar.java)
is a **component**: a part shared by many pages. `pageFactoryStyle` in `PageObjectsTest` shows the
older `@FindBy` style and why it is no longer the first choice.

### Common mistake

Putting assertions inside page objects. The page object says what is on the page; the test decides
whether that is right.

## Idea: listening to the browser with BiDi (topic 18)

### What it is

WebDriver BiDi is a two-way connection: the browser can tell the test things as they happen, such
as console messages and JavaScript errors.

### Why we need it

A page can look fine while its JavaScript throws errors in the background. BiDi lets a test fail on them.

### Cricket comparison

The stump microphone. The broadcast picture shows the ball, but the stump mic catches the edge
nobody saw.

### In this repository

[`BiDiConsoleTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson18_bidi/BiDiConsoleTest.java):
`consoleMessages` and `javaScriptErrors` on [`console.html`](../../src/test/resources/site/console.html).
[Chapter 5](05-ui-and-ux-quality.md) goes further with network checks (topic 27).

### Common mistake

Reading the events straight after the click. They arrive a moment later; wait for them.

## Idea: parallel runs (topic 19)

### What it is

Running several tests at the same time, each with its own browser.

### Why we need it

400 tests at 10 seconds each take over an hour one by one, and about 8 minutes eight at a time.

### Cricket comparison

Nets practice with several lanes. Many batters train at once, each in his own lane with his own
bowler. Share one lane and they get in each other's way.

### In this repository

[`ParallelBrowsersTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson19_parallel/ParallelBrowsersTest.java).
Run everything in parallel with
`./mvnw test -Djunit.jupiter.execution.parallel.mode.default=concurrent`.

### Common mistake

Sharing one `WebDriver` in a `static` field. Two tests then drive the same browser and fail at
random. Every test needs its own browser and its own data.

## Idea: Selenium Grid (topic 20)

### What it is

A Grid runs browsers on other machines. The **hub** takes the test's request and sends it to a
**node** that has the browser asked for.

### Why we need it

To test many browsers and versions, or more tests at once than one machine can run. Cloud services
such as LambdaTest and BrowserStack are Grids you rent.

### Cricket comparison

The team selector. The captain asks for "a left-arm spinner"; the selector picks one from the squad
who is free, and sends him out.

### In this repository

[`RemoteGridTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson20_remote_grid/RemoteGridTest.java)
and [`docker-compose.yml`](../../docker-compose.yml). Start a Grid with `docker compose up -d`, then
`SELENIUM_REMOTE_URL=http://localhost:4444 ./mvnw test -Dgroups=remote`. Without that variable the
test is skipped, so the normal build does not need Docker.

### Common mistake

Hard-coding the Grid's address in the test. Read it from a setting, so the same test runs on your
laptop, a Docker Grid or a cloud Grid.

## Try it yourself

1. Add a row to `logins.csv` for a case that is not there yet, and run `DataDrivenLoginTest`.
2. Add a method `currentBatters()` to the worked example's `ScoreboardPage` that returns the two
   "not out" names, and use it in a new test.
3. Run all tests in parallel and compare the total time with a normal run.

## Quiz

1. What goes in a page object, and what never does?
   <details><summary>Answer</summary>Locators and the page's actions go in. Assertions stay in the test.</details>
2. Why is a static `WebDriver` a problem in parallel runs?
   <details><summary>Answer</summary>All tests share one browser, so they click over each other and fail at random.</details>
3. `@CsvFileSource` or `@MethodSource`?
   <details><summary>Answer</summary>A CSV file for plain rows anyone can review; a method for generated data or Java objects.</details>
4. What does the hub of a Grid do?
   <details><summary>Answer</summary>It takes the test's request for a browser and sends it to a free node that has that browser.</details>

## Summary

- One method, many rows: data-driven tests.
- Page objects hide locators; tests keep the assertions.
- BiDi lets the browser report errors back to the test.
- Parallel runs need one browser per test; a Grid gives you many browsers.

## Next

[Chapter 5: UI and UX quality](05-ui-and-ux-quality.md). Interview questions: [interview-prep.md](../interview-prep.md).
