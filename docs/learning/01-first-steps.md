# Chapter 1: first steps (topics 1 to 4)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Beginner
- **You need first:** [Chapter 0](00-start-from-zero.md) and the [worked example](worked-example-cricket.md)
- **By the end you can:** start a browser, find elements, read their state, and wait for a slow page

## The big picture

```mermaid
flowchart LR
  A[Start the browser<br/>topic 1] --> B[Open a page]
  B --> C[Find an element<br/>topic 2: locators]
  C --> D{Ready yet?<br/>topic 4: waits}
  D -->|not yet| D
  D -->|yes| E[Read or use it<br/>topic 3: element state]
  E --> F[Assert]
  F --> G[Quit the browser]
```

## Idea: the first script (topic 1)

### What it is

A few lines of Java that start Chrome, open a page, read its title and close the browser.

### Why we need it

Every browser test, however large, starts with these same steps. Get them right once and every
later topic builds on them.

### Cricket comparison

Walking out to bat: pads on, take guard, face the first ball, walk back. Every innings starts and
ends the same way, whatever happens in between.

### In this repository

- [`FirstScriptExample.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson01_first_script/FirstScriptExample.java):
  the script as a `main()` program. Run it with `./mvnw -q test-compile exec:java -Dheadless=false`
  and watch the browser open.
- [`FirstScriptTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson01_first_script/FirstScriptTest.java):
  the same steps as a JUnit test, which fails the build by itself when the title is wrong.

### Common mistake

Calling `quit()` only at the end of the happy path. If a line before it throws, the browser stays
open. Put `quit()` in a `finally` block, or let `@BrowserTest` do it.

## Idea: locators (topic 2)

### What it is

A locator is the address of an element on the page: by `id`, by `name`, by CSS selector, by XPath,
or by its visible text.

### Why we need it

Selenium cannot click "the blue button". It needs an exact, repeatable way to find it.

### Cricket comparison

Fielding positions. "Third man" or "deep square leg" tells every fielder exactly where to stand.
"Over there somewhere" does not. A good locator is a named fielding position.

### In this repository

[`LocatorsTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson02_locators/LocatorsTest.java)
tries every kind on [`locators.html`](../../src/test/resources/site/locators.html), and
[`RelativeLocatorsTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson02_locators/RelativeLocatorsTest.java)
finds elements by what is near them ("the field below the label").

Choose in this order: `id` or a test id such as `data-testid`, then `name`, then a short CSS
selector, then XPath when you must match text or walk up the page.

### Common mistake

Copying the absolute XPath that the browser offers (`/html/body/div[2]/div[1]/form/input[3]`). It
breaks as soon as anyone adds a `div`. Write a short locator that says what the element is.

## Idea: element state (topic 3)

### What it is

Questions you ask an element: is it displayed, enabled, selected? What is its text, its attribute,
its current value?

### Why we need it

Most checks in a test are about state: "the button is disabled until the form is filled", "the box
is ticked", "the field shows 10".

### Cricket comparison

Reading the scoreboard at a glance: the score, who is on strike, whether a review is left. The
board does not change anything; it tells you how things stand right now.

### In this repository

[`ElementStateTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson03_elements/ElementStateTest.java)
shows the difference between an **attribute** (what the HTML says) and a **property** (what the
page has now, after a user typed). It also uses **soft assertions**, which report every failed
check in a test instead of stopping at the first one.

### Common mistake

Reading `getAttribute("value")` and expecting what the user typed. Use `getDomProperty("value")`:
the attribute keeps the value the page started with.

## Idea: waits (topic 4)

### What it is

A wait pauses the test until something is true: the element is visible, the text has changed, the
button is enabled.

### Why we need it

Pages load data in the background. A test that reads too early reads the old page and fails, even
though nothing is broken. That is the most common cause of **flaky tests**, tests that pass and
fail with no code change.

### Cricket comparison

A fielder under a high catch does not close his hands at a fixed moment. He watches the ball and
closes them when it arrives. `Thread.sleep` is closing your hands after two seconds, whatever the
ball does. An explicit wait watches the ball.

### In this repository

[`WaitsTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson04_waits/WaitsTest.java)
on [`waits.html`](../../src/test/resources/site/waits.html):

- **Explicit wait** (`WebDriverWait`): checks a condition again and again until it is true or the
  time runs out. Use it by default.
- **Fluent wait**: an explicit wait where you also choose how often to check and which errors to ignore.
- **Implicit wait**: makes every `findElement` retry for a while. It only checks that the element
  exists, not that it is visible, and mixing it with explicit waits makes timeouts add up.

The scoreboard's `bowlNextBall()` in the [worked example](worked-example-cricket.md#step-3-wait-for-the-next-ball-explicit-waits)
is an explicit wait in a real test.

### Common mistake

Fixing a flaky test by adding `Thread.sleep(3000)`. It makes every run 3 seconds slower and still
fails on a slow day. Wait for the thing the test needs.

## Try it yourself

1. Run topic 2 with the browser visible:
   `./mvnw test -Dtest='io.github.logeshlodi.selenium.lesson02_locators.**' -Dheadless=false`.
2. In `LocatorsTest`, change one `By.id(...)` to a CSS selector that finds the same element. The
   test should still pass.
3. In `WaitsTest`, shorten a wait's timeout to 100 milliseconds and read the `TimeoutException`.

## Quiz

1. Which locator should you try first, and why?
   <details><summary>Answer</summary>An id or a test id such as <code>data-testid</code>: short, unique and not tied to the page's layout or styling.</details>
2. What does `findElements` return when nothing matches?
   <details><summary>Answer</summary>An empty list. <code>findElement</code> (without the s) throws <code>NoSuchElementException</code> instead.</details>
3. Attribute or property: which one shows what the user just typed into a field?
   <details><summary>Answer</summary>The property (<code>getDomProperty("value")</code>). The attribute still holds the starting value from the HTML.</details>
4. Why is `Thread.sleep` a bad wait?
   <details><summary>Answer</summary>It always waits the full time, even when the page is ready, and it still fails when the page is slower than the guess.</details>

## Summary

- Start, open, check, quit: every test has these steps.
- Prefer ids and test ids; never copy absolute XPaths.
- Attributes are the HTML as written; properties are the page now.
- Wait for a condition, never for a fixed time.

## Next

[Chapter 2: interactions](02-interactions.md). Interview questions for topics 1 to 4 are in
[interview-prep.md](../interview-prep.md).
