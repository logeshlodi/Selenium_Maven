# Glossary

Every word the chapters use that a beginner may not know, in plain English. Cricket comparisons
where they help.

| Word | What it means |
| --- | --- |
| **Accessibility** | Whether people with disabilities can use the page: with a screen reader, only a keyboard, or large text. |
| **Alert** | A pop-up box from the browser (OK, or OK and Cancel). The page waits until someone answers it. |
| **Arrange, act, assert** | The three parts of a test: set things up, do the action, check the result. |
| **Assertion** | The line that checks a result, such as `assertThat(score).isEqualTo("CHE 182/3")`. If it is wrong, the test fails. |
| **Attribute** | A value written in the HTML, such as `id="score"`. It shows how the page started. |
| **axe-core** | A free set of accessibility rules that can scan a page. |
| **Baseline** | An approved picture that a visual check compares new screenshots with. |
| **BiDi (WebDriver BiDi)** | A two-way connection: the browser can send events to the test as they happen, like a stump microphone. |
| **Browser driver** | A small program (chromedriver, geckodriver, msedgedriver) that takes Selenium's commands and controls one browser. |
| **CI (continuous integration)** | A server that builds and tests the code on every change. Here it is GitHub Actions. |
| **Component** | A part of a page used on many pages, such as a navigation bar, with its own small page object. |
| **Cookie** | A small note a website stores in the browser, such as "this person is logged in". |
| **CSS selector** | A short way to find elements by tag, id, class or attribute: `#score`, `[data-testid='need']`. |
| **CSV file** | A plain text table: one row per line, values separated by commas. |
| **Data-driven test** | One test method that runs once per row of data, like a bowling machine working through a list of deliveries. |
| **`data-testid`** | An attribute added to HTML only so tests can find the element. It does not change when the page is restyled. |
| **Element** | One thing on a page: a button, a field, a heading, a table cell. |
| **Explicit wait** | A wait for one condition, checked again and again until it is true or time runs out. |
| **Flaky test** | A test that sometimes passes and sometimes fails with no change to the code. Usually a missing wait. |
| **Frame (iframe)** | A web page inside another web page. Selenium must switch into it first, like walking into the dressing room. |
| **Grid (Selenium Grid)** | Machines that run browsers for tests: a hub sends each request to a free node. |
| **Handle (window handle)** | The id of one tab or window. |
| **Headless** | A browser running with no window on screen. Faster, and what CI uses. |
| **HTML** | The language web pages are written in: tags such as `<table>`, `<button>`, `<input>`. |
| **Implicit wait** | A setting that makes every `findElement` retry for a while. Not mixed with explicit waits. |
| **JUnit** | The Java test framework here: it finds `@Test` methods, runs them and writes the report. |
| **Locator** | How Selenium finds an element: by id, name, CSS selector, XPath or text. Like a named fielding position. |
| **Maven** | The build tool: downloads libraries and runs the tests. `./mvnw` is its wrapper. |
| **Mock** | A fake answer the test gives instead of the real server. |
| **Page object** | A class for one page that holds its locators and actions, so tests never touch locators. |
| **Parallel run** | Running several tests at once, each with its own browser, like several net lanes. |
| **Property** | The value an element has right now, after the user or the page changed it. |
| **Regression** | Something that used to work and is now broken. Tests that run on every change catch them. |
| **Responsive layout** | A page that rearranges itself for phone, tablet and desktop widths. |
| **Selenium Manager** | The part of Selenium that finds or downloads the right browser driver by itself. |
| **Selenium WebDriver** | The library that lets Java code control a browser. |
| **Shadow DOM, shadow root** | A hidden inside part of a web component. Normal locators cannot see in; `getShadowRoot()` can. |
| **Smoke test** | A small set of the most important tests, run first to see if anything big is broken. |
| **Soft assertion** | An assertion that records a failure and carries on, so one test reports every wrong value. |
| **Strike rate** | In cricket, runs scored per 100 balls faced. The worked example tests it. |
| **Surefire** | The Maven plugin that runs the tests and writes reports to `target/surefire-reports`. |
| **Test case** | One check written down: what to do, and what should happen. |
| **Test data** | The values a test uses, such as the batters in `cricket-batters.csv`. Never real passwords. |
| **Visual check** | Comparing a screenshot with a baseline, pixel by pixel. |
| **XPath** | A way to find elements by walking the page's tree, useful for "the button in the row that says Rohan Iyer". |
