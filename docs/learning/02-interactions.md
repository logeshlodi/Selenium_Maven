# Chapter 2: interactions (topics 5 to 10)

## About this chapter

- **Read time:** 30 minutes
- **Level:** Beginner
- **You need first:** [Chapter 1](01-first-steps.md)
- **By the end you can:** drive the mouse and keyboard, and work inside frames, windows, alerts and shadow roots

## The big picture

Most elements are on the page itself. Some live in a separate "room" that Selenium must step into
first, and step out of afterwards.

```mermaid
flowchart TB
  P[Main page] -->|"switchTo().frame"| F[Frame: a page inside the page]
  F -->|"switchTo().defaultContent"| P
  P -->|"switchTo().window"| W[Another tab or window]
  W -->|"switchTo().window original"| P
  P -->|"switchTo().alert"| A[Alert box]
  A -->|accept or dismiss| P
  P -->|getShadowRoot| S[Shadow root: a hidden part of a component]
  P -->|Actions| M[Mouse and keyboard: hover, drag, keys]
  P -->|JavascriptExecutor| J[Run JavaScript in the page]
```

## Idea: mouse and keyboard actions (topic 5)

### What it is

The `Actions` class builds a sequence of low-level moves: move to, press, hold, release, type keys,
then `perform()` plays them.

### Why we need it

Hover menus, double clicks, right clicks, drag and drop and key combinations such as Ctrl+A cannot
be done with a plain `click()`.

### Cricket comparison

A bowler's run-up: several steps, a jump, the arm, the release, done as one action. `Actions`
records the steps, and `perform()` is the delivery.

### In this repository

[`ActionsTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson05_actions/ActionsTest.java)
on [`actions.html`](../../src/test/resources/site/actions.html): `hover`, `doubleAndRightClick`,
`keyboard`, `dragAndDrop` and `dragAndDropStepByStep`, which builds drag and drop from press, move
and release.

### Common mistake

Building the actions and forgetting `perform()`. Nothing happens and no error is shown.

## Idea: frames (topic 6)

### What it is

A frame (`<iframe>`) is a web page shown inside another web page. Selenium sees only one of them at
a time.

### Why we need it

Payment forms, videos, maps and editors often sit in frames. An element in a frame is "not found"
until you switch into it.

### Cricket comparison

The dressing room. From the field, you cannot speak to a player inside it; you walk in first, then
walk back out to the field.

### In this repository

[`FramesTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson06_frames/FramesTest.java):
`notVisibleFromTop` proves the element cannot be found from outside, then `switchByName`,
`switchByIndex` and `nestedFrames` go in. `parentFrame()` goes up one level, `defaultContent()` goes
back to the main page.

### Common mistake

Switching into a frame and forgetting to switch back, so every later locator fails.

## Idea: windows and tabs (topic 7)

### What it is

Each tab or window has a **handle**, a text id. `switchTo().window(handle)` moves Selenium to it.

### Why we need it

Links that open in a new tab, and pop-ups such as "Sign in with Google", leave Selenium in the old
window until you switch.

### Cricket comparison

A split-screen broadcast showing two grounds. You choose which ground's commentary you listen to;
the other match goes on without you.

### In this repository

[`WindowsTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson07_windows/WindowsTest.java):
`linkOpensTab`, `popup`, `newWindowFromSelenium` and `switchToOtherThan`, which finds "the handle
that is not the one I started in".

### Common mistake

`close()` and `quit()` mix-ups. `close()` closes the current window only; `quit()` ends the whole
browser session.

## Idea: alerts (topic 8)

### What it is

A browser pop-up box: an alert (OK), a confirm (OK or Cancel) or a prompt (type text, then OK).

### Why we need it

While the box is open, the page below cannot be used. Every other command fails until the test
accepts or dismisses it.

### Cricket comparison

The umpire signalling a review. Play stops, and nothing else happens until the decision is given.

### In this repository

[`AlertsTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson08_alerts/AlertsTest.java)
on [`alerts.html`](../../src/test/resources/site/alerts.html): `alert`, `confirm` and `prompt`, each
waiting with `ExpectedConditions.alertIsPresent()` first.

### Common mistake

Trying to find an element on the page while an alert is open. Handle the alert first.

## Idea: running JavaScript (topic 9)

### What it is

`JavascriptExecutor.executeScript(...)` runs JavaScript inside the page and can return a value to Java.

### Why we need it

To scroll, read things Selenium has no method for, or set up a page state quickly.

### Cricket comparison

A substitute fielder: useful in a fix, but he cannot bat or bowl. JavaScript can do things, but a
JavaScript click skips the checks a real user's click goes through.

### In this repository

[`JavaScriptExecutorTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson09_javascript/JavaScriptExecutorTest.java)
on [`long-page.html`](../../src/test/resources/site/long-page.html): `returnValues` shows that a
JavaScript number comes back to Java as a `Long` or a `Double`; `scrollWithJavaScript` and
`scrollWithActions` compare two ways to scroll.

### Common mistake

Using a JavaScript click to "fix" an element that is covered or disabled. The real user cannot click
it either, so the test now hides a real bug.

## Idea: Shadow DOM (topic 10)

### What it is

Some web components keep their insides in a **shadow root**, a separate tree that normal locators
from the page cannot see.

### Why we need it

Modern design systems (and the browser's own controls) use Shadow DOM. Without this you cannot test them.

### Cricket comparison

The team huddle. The crowd sees the players together but cannot hear the plan. Only someone who
steps inside the huddle hears it.

### In this repository

[`ShadowDomTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson10_shadow_dom/ShadowDomTest.java)
on [`shadow-dom.html`](../../src/test/resources/site/shadow-dom.html): `hiddenFromNormalLocators`,
then `getShadowRoot()` in `insideShadowRoot` and `nestedShadowRoots`. Inside a shadow root use CSS
selectors; XPath does not work there.

### Common mistake

Trying XPath inside a shadow root. Use a CSS selector.

## Try it yourself

1. Run topic 6 with the browser visible and watch which frame is highlighted.
2. In `AlertsTest`, remove the `accept()` from one test and read the error the next command gives.
3. Write a JavaScript one-liner that returns the page's title, and compare it with `driver.getTitle()`.

## Quiz

1. An element is in an iframe. What must you do before `findElement`?
   <details><summary>Answer</summary>Switch into the frame with <code>driver.switchTo().frame(...)</code>, and switch back with <code>defaultContent()</code> afterwards.</details>
2. What does `perform()` do in `Actions`?
   <details><summary>Answer</summary>It plays the moves you built. Without it, nothing happens.</details>
3. `close()` or `quit()` at the end of a test?
   <details><summary>Answer</summary><code>quit()</code>: it ends the whole session. <code>close()</code> closes only the current window.</details>
4. Why is a JavaScript click risky?
   <details><summary>Answer</summary>It clicks elements a real user cannot (covered, hidden, disabled), so the test can pass while users are stuck.</details>

## Summary

- `Actions` for the mouse and keyboard, then `perform()`.
- Frames, windows and alerts each need a `switchTo()` in and a way back.
- JavaScript is a tool of last resort for user actions.
- Shadow roots need `getShadowRoot()` and CSS selectors.

## Next

[Chapter 3: real pages](03-real-pages.md). Interview questions: [interview-prep.md](../interview-prep.md).
