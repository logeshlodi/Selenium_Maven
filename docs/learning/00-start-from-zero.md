# Chapter 0: start from zero

## About this chapter

- **Read time:** 20 minutes
- **Level:** Beginner, no testing or programming needed
- **You need first:** nothing. A computer with this repository on it helps, see [Setup](../setup-and-troubleshooting.md).
- **By the end you can:** explain what testing and Selenium are, and run your first test

## The big picture

```mermaid
flowchart LR
  T[Your test code in Java] -->|commands| S[Selenium WebDriver]
  S -->|WebDriver protocol| D[Browser driver]
  D --> B[Chrome, Firefox or Edge]
  B -->|the page| W[A web page]
  B -->|what it sees| T
  T --> R{Pass or fail?}
```

Your test tells Selenium what to do. Selenium tells the browser. The browser shows the page and
reports back what is on it. Your test then checks whether that is what it should be.

## Idea: software testing

### What it is

Testing means checking that software does what it should. You try it, you compare what happens
with what should happen, and you report any difference.

### Why we need it

Software is written by people, and people make mistakes. A bug found by a tester costs a little.
The same bug found by a customer costs money, time and trust.

### Cricket comparison

Think of the third umpire. The on-field umpire gives a decision, and the third umpire checks it
against the replay before it counts. A tester is the third umpire for software: nothing goes out
until someone has checked it against what should happen.

The comparison stops here: an umpire checks one decision, while a tester checks the same things
again and again, every time the software changes.

### In this repository

Every Java class ending in `Test` under `src/test/java` is one set of checks. Open
[`lesson01_first_script/FirstScriptTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson01_first_script/FirstScriptTest.java):
it opens a page and checks its title.

### Common mistake

Believing that "no bugs found" means "no bugs". Testing shows that bugs are there. It can never
prove that none are left. Good testers choose their checks so that the important bugs are found first.

## Idea: manual and automated testing

### What it is

In manual testing a person clicks through the app. In automated testing a program does the clicks
and the checks, and a person reads the result.

### Why we need it

A person gets tired and bored doing the same 200 checks before every release. A program runs them
in minutes, the same way every time, even at 3 AM.

### Cricket comparison

Ball-tracking (Hawk-Eye) follows every ball the same way, every time, all day. A commentator's eye
is better at noticing something new and odd. Teams use both, and so do testers: automation for the
repeated checks, people for exploring.

### In this repository

This whole repository is automated tests. `./mvnw verify` runs all of them. The worked example in
[the cricket scoreboard](worked-example-cricket.md) shows the same checks done by hand first, then
by a test.

### Common mistake

Automating everything. Automate the checks that repeat and matter. Explore the rest by hand.

## Idea: Selenium WebDriver

### What it is

Selenium WebDriver is a free tool that lets a program control a web browser: open a page, click,
type and read what the page shows.

### Why we need it

Without it, a program cannot use a website the way a person does. With it, your Java code can be
the person at the keyboard.

### Cricket comparison

A captain does not bowl every ball himself. He tells the bowler what to bowl and where to put the
fielders. Your test is the captain, Selenium passes the instructions on, and the browser is the
bowler who actually does it.

### In this repository

[`support/Browser.java`](../../src/test/java/io/github/logeshlodi/selenium/support/Browser.java)
starts the browser. Selenium Manager, which comes inside Selenium, finds or downloads the right
browser driver for you.

### Common mistake

Forgetting to close the browser. Every test must end with `driver.quit()`, or old browsers pile up
and slow the computer down. In this repository `@BrowserTest` does it for you, even when a test fails.

## Idea: a test, a check and a report

### What it is

A test is a small piece of code with three parts: **arrange** (open the page), **act** (click or
type) and **assert** (check the result). The report lists every test with a tick or a cross.

### Why we need it

Three clear parts make a test easy to read. A report lets anyone see in a minute what works and
what broke.

### Cricket comparison

A scorecard. Each ball is recorded the same way (bowler, batter, runs), so anyone can read the
match afterwards. A test report is the scorecard of a test run.

### In this repository

Run the smoke tests, a small set of the most important checks:

```bash
./mvnw test -Psmoke
```

Then open `target/surefire-reports` to see one file per test class.

### Common mistake

A test with no assert. It clicks and types but checks nothing, so it passes even when the page is
broken. Every test needs at least one `assertThat(...)`.

## Idea: Java, Maven and JUnit

### What it is

- **Java** is the programming language the tests are written in.
- **Maven** builds the project: it downloads the libraries and runs the tests. `./mvnw` is a small
  script that downloads the right Maven for you.
- **JUnit** is the test framework: it finds methods marked `@Test`, runs them and writes the report.

### Why we need it

Selenium only controls the browser. You still need a language to write steps in, a tool to build
and run them, and a framework to say which code is a test and whether it passed.

### Cricket comparison

Selenium is the bat. Java is the player's skill, Maven is the kit bag that brings everything to the
ground, and JUnit is the umpire who decides whether each ball was out or not out.

### In this repository

[`pom.xml`](../../pom.xml) lists every library and its version. Each library line says why it is there.

### Common mistake

Installing Maven by hand and getting a different version. Use `./mvnw` (`mvnw.cmd` on Windows):
everyone then builds with the same Maven.

## Try it yourself

1. Run `./mvnw test -Psmoke` and count how many tests ran.
2. Open [`welcome.html`](../../src/test/resources/site/welcome.html) in your browser. Find its title.
   Now find the same title in `FirstScriptTest.java`.
3. Change `"Welcome: Practice Travels"` in `FirstScriptTest` to another title, run the test again,
   and read the failure message. Put it back afterwards.

## Quiz

1. What are the three parts of a test?
   <details><summary>Answer</summary>Arrange (set up and open the page), act (click or type), assert (check the result).</details>
2. Who talks to the browser directly: your test or the browser driver?
   <details><summary>Answer</summary>The browser driver. Your test talks to Selenium, Selenium talks to the driver, and the driver controls the browser.</details>
3. Why use `./mvnw` and not your own Maven?
   <details><summary>Answer</summary>The wrapper downloads the Maven version the project was built with, so everyone gets the same build.</details>
4. Does "all tests passed" mean the software has no bugs?
   <details><summary>Answer</summary>No. It means the things the tests check work. Bugs can hide where no test looks.</details>

## Summary

- Testing compares what happens with what should happen.
- Automation repeats checks quickly and the same way every time.
- Selenium lets Java code control a real browser.
- A test arranges, acts and asserts.
- `./mvnw` builds and runs everything.

## Next

[Worked example: the live cricket scoreboard](worked-example-cricket.md), then
[Chapter 1: first steps](01-first-steps.md).
