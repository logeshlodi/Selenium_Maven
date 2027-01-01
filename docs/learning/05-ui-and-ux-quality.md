# Chapter 5: UI and UX quality (topics 21 to 27)

## About this chapter

- **Read time:** 30 minutes
- **Level:** Intermediate
- **You need first:** [Chapter 4](04-framework-skills.md)
- **By the end you can:** check accessibility, layouts and visuals, write precise XPath and CSS, handle unusual controls and check network calls

## The big picture

A page can "work" and still be hard to use. These checks look at how it feels to people.

```mermaid
mindmap
  root((A page people can use))
    Accessibility
      Screen readers
      Keyboard only
    Responsive layout
      Phone
      Tablet
      Desktop
    Looks right
      Visual baselines
    Browser features
      Print
      Offline
      Passkeys
    Hard controls
      Sliders
      Date pickers
      Pages of results
    Network and console
      Mocked answers
      Server errors
```

## Idea: accessibility (topic 21)

### What it is

Checking that people who use a screen reader, only a keyboard, or large text can still use the page.
axe-core is a free set of rules that scans a page for common problems, such as images with no text
or fields with no label.

### Why we need it

About one person in six has a disability. In many countries accessibility is also the law.

### Cricket comparison

Stadium access for every fan: ramps, commentary on the radio for those who cannot see the field,
big screens for those far away. The match is the same; more people can follow it.

### In this repository

[`AccessibilityTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson21_accessibility/AccessibilityTest.java):
`scanFindsProblems` on [`a11y-broken.html`](../../src/test/resources/site/a11y-broken.html),
`fixedFormPasses` on [`a11y-fixed.html`](../../src/test/resources/site/a11y-fixed.html), then
`keyboardOrder` and `focusIsVisible`, which no scanner can check for you.

### Common mistake

Trusting the scanner alone. It finds only the problems a rule can spot, such as a missing label. Tab through the page yourself too.

## Idea: responsive layout (topic 22)

### What it is

Checking the page at phone, tablet and desktop widths: the menu folds away, nothing scrolls
sideways, buttons are big enough to tap.

### Why we need it

Most visitors use a phone. A layout that only works on a laptop loses them.

### Cricket comparison

The same match on a phone, a TV and the stadium screen. The score must be readable on each.

### In this repository

[`ResponsiveLayoutTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson22_responsive/ResponsiveLayoutTest.java):
`layoutAtEachWidth`, `menuFoldsAway`, `tapTargets` and `mobileEmulation` on
[`responsive.html`](../../src/test/resources/site/responsive.html).

### Common mistake

Resizing the window and not checking the new size. `setSize` includes the browser's frame, so read
`window.innerWidth` to know what the page really got.

## Idea: visual checks (topic 23)

### What it is

Comparing a screenshot of an element with a saved, approved picture (the **baseline**), pixel by pixel.

### Why we need it

A wrong colour, an overlapping label or a missing icon passes every functional test. Only a picture
comparison catches it.

### Cricket comparison

Checking the team kit against the official design before the match: same colours, logo in the same
place. Anything different gets noticed.

### In this repository

[`VisualCheckTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson23_visual/VisualCheckTest.java):
`stableAfterMasking` hides the clock so it cannot fail the check, `cssChangeIsCaught` shows a real
catch, and `baselineWorkflow` shows how a new baseline is approved.

### Common mistake

Comparing the whole page. Adverts, dates and animations change every run. Compare one element and
mask anything that moves.

## Idea: browser features (topic 24)

### What it is

Selenium 4 can print a page to PDF, switch the network off and on, and sign in with a test passkey.

### Why we need it

Invoices must print, apps must say something sensible offline, and passkeys are replacing passwords.

### In this repository

[`BrowserFeaturesTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson24_browser_features/BrowserFeaturesTest.java):
`printToPdf`, `offlineAndBack` and `passkeySignUp` with a virtual authenticator.

### Cricket comparison

Rain delay rules. Nobody plans for rain, but the ground staff practise covering the pitch, and the
rules say exactly what happens to the score.

### Common mistake

Testing only the online path. Switch the network off and check what the user is told.

## Idea: XPath and CSS in depth (topic 25)

### What it is

Precise locators for hard cases: the button in the row that holds some text, the label next to a
field, the second link.

### Why we need it

Real pages have no ids on half their elements, and generated ids change every load.

### Cricket comparison

"The fielder to the left of first slip." You locate someone by their place next to someone you
already know.

### In this repository

[`XPathAndCssTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson25_xpath_css/XPathAndCssTest.java)
on [`xpath.html`](../../src/test/resources/site/xpath.html): `followingSibling`, `parentAndAncestor`,
`cellByHeader`, `dynamicIds`, `indexes` and the CSS `:has()` selector in `has`.

### Common mistake

Reading `(//a)[2]` as "the second link inside each parent". It means the second link on the whole
page; `//a[2]` is the one that means "second inside its parent".

## Idea: more controls (topic 26)

### What it is

Controls that are not plain HTML: custom drop-downs built from `div`s, sliders, date pickers,
tooltips, modal dialogs, lists that load more as you scroll, and tables split into pages.

### Why we need it

`Select` only works with a real `<select>`. Modern apps build their own controls, and each needs its
own approach.

### Cricket comparison

A new format, such as the Hundred: most skills carry over, but some rules are different, and you
learn them before the first match.

### In this repository

[`MoreControlsTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson26_more_controls/MoreControlsTest.java):
`customDropDown`, `slider`, `datePicker`, `modalDialog`, `infiniteList` and `tableInPages`, and
[`BrowserPermissionsTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson26_more_controls/BrowserPermissionsTest.java)
for the browser's own questions (location, notifications).

### Common mistake

Using `Select` on a custom drop-down. Click it open, then click the option like a user does.

## Idea: network and console checks (topic 27)

### What it is

With BiDi, a test can record every request the page makes, answer some of them itself (a
**mock**), return a server error on purpose, or block a call.

### Why we need it

To test error messages without breaking a real server, and to fail a test when the page makes a
call that fails or logs an error.

### Cricket comparison

A practice match where the coach tells the bowler exactly what to bowl, so the batter can practise
the one shot he finds hard.

### In this repository

[`BiDiNetworkTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson27_bidi_network/BiDiNetworkTest.java):
`mockApiResponse`, `simulateServerError`, `blockTrackingCall`; and
[`ConsoleChecksTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson27_bidi_network/ConsoleChecksTest.java):
`javaScriptErrorFailsTheCheck`.

### Common mistake

Leaving a mock on for the next test. Start each test with a fresh browser, as `@BrowserTest` does.

## Try it yourself

1. Run `AccessibilityTest` and read the list of problems axe finds on the broken form.
2. Add a width to `layoutAtEachWidth` (for example 360 pixels, a small phone) and run it.
3. Mock the practice page's API with a different answer and check the page shows it.

## Quiz

1. What can an accessibility scanner not check?
   <details><summary>Answer</summary>Whether the keyboard order makes sense, whether focus is visible, and whether the words make sense to a person. Check those by hand or with your own tests.</details>
2. Why compare one element in a visual check, not the page?
   <details><summary>Answer</summary>Other parts of the page change every run (clocks, adverts), which would fail the check for no real reason.</details>
3. What does a network mock let you test?
   <details><summary>Answer</summary>What the page does with an answer you choose, such as an error, without changing the real server.</details>

## Summary

- Scan for accessibility and test the keyboard yourself.
- Check each screen width; read the real inner width.
- Visual checks compare one element and mask what moves.
- BiDi mocks and records network calls.

## Next

The [learning order](README.md) has where to go next. Interview questions for every topic:
[interview-prep.md](../interview-prep.md).
