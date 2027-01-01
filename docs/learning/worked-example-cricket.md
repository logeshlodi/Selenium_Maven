# Worked example: the live cricket scoreboard

Your first real test, one step at a time, on a page you already know how to read: a live cricket
score. About 30 minutes. The teams and players are made up.

- **Page:** [`src/test/resources/site/cricket-scoreboard.html`](../../src/test/resources/site/cricket-scoreboard.html)
- **Test data:** [`src/test/resources/data/cricket-batters.csv`](../../src/test/resources/data/cricket-batters.csv)
- **Code:** [`lesson00_cricket_worked_example`](../../src/test/java/io/github/logeshlodi/selenium/lesson00_cricket_worked_example)
- **Run it all:** `./mvnw test -Dtest='io.github.logeshlodi.selenium.lesson00_cricket_worked_example.**'`

## The match

Chennai Chargers are chasing 251 against Mumbai Mavericks. After 32 overs they are 182 for 3.
Rohan Iyer (64 off 58 balls) and Kabir Nair (31 off 37) are batting. Sanjay Pillai is about to bowl
over 33. Each press of **Bowl next ball** plays the next ball of that over: 4, 1, 0, 6, 2, 1.

```mermaid
sequenceDiagram
  participant T as Test (CricketScoreboardTest)
  participant P as Page object (ScoreboardPage)
  participant B as Browser
  participant S as Scoreboard page
  T->>P: bowlNextBall()
  P->>B: click "Bowl next ball"
  B->>S: click event
  Note over S: 0.8 seconds: "Ball in progress..."
  S-->>B: score 186/3, overs 32.1, commentary "FOUR"
  P->>B: wait until the overs change
  B-->>P: "(32.1 ov)"
  T->>P: score()
  P-->>T: "CHE 186/3"
  T->>T: assertThat(score).isEqualTo("CHE 186/3")
```

## Step 0: test it by hand first

Open the page in a browser (double-click the file, or run any test and open the practice site).
Write down what you expect before you click:

| You do | You expect |
| --- | --- |
| Nothing | `CHE 182/3`, `(32.0 ov)`, `Need 69 runs from 108 balls` |
| Press **Bowl next ball** once | A FOUR: `CHE 186/3`, `(32.1 ov)`, Iyer 68 with 8 fours |
| Press it twice more | A single, then a dot ball to Nair: `CHE 187/3` |
| Choose Mumbai Mavericks | Their five players, with Sanjay Pillai |

This table is a set of **test cases**: what to do and what should happen. The rest of this page
turns each row into code.

## Step 1: test the arithmetic without a browser

A strike rate is runs for every 100 balls: 64 off 58 is `64 × 100 ÷ 58 = 110.3`. That is a rule, not
something only a browser can show, so it gets a plain Java test that runs in milliseconds.

[`StrikeRate.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson00_cricket_worked_example/StrikeRate.java):

```java
return BigDecimal.valueOf(runs * 100L).divide(BigDecimal.valueOf(balls), 1, RoundingMode.HALF_UP);
```

[`StrikeRateTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson00_cricket_worked_example/StrikeRateTest.java)
checks every batter in the CSV file, plus two edge cases a scorer knows: a batter on 0 off 0 balls,
and a negative number of runs.

```java
@ParameterizedTest(name = "{0}: {1} off {2} is {3}")
@CsvFileSource(resources = "/data/cricket-batters.csv", numLinesToSkip = 1)
void matchesTheScorecard(String batter, int runs, int balls, String strikeRate) {
    assertThat(StrikeRate.of(runs, balls)).as(batter).hasToString(strikeRate);
}
```

Run it with no browser at all: `./mvnw test -Dtest=StrikeRateTest`.

**Why first:** the fastest, most stable tests check the rules. Keep the browser for what only a
browser can show.

## Step 2: find things on the page (locators)

A **locator** tells Selenium how to find an element. The score has a `data-testid` attribute that
exists only for tests, so it will not change when someone restyles the page:

```java
private static final By SCORE = By.cssSelector("[data-testid='score']");
```

The test reads it and checks it:

```java
assertThat(scoreboard.score()).isEqualTo("CHE 182/3");
```

## Step 3: wait for the next ball (explicit waits)

After the click, the page takes 0.8 seconds to show the ball, like a real score app waiting for the
next update. If the test reads the score at once, it reads the old one and fails. So the page
object waits until the overs change:

```java
driver.findElement(BOWL).click();
wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(OVERS, oversBefore)));
```

The wait checks every half second and moves on the moment the page is ready. Never use
`Thread.sleep(1000)`: it always waits the full second, and fails when the page is slower than that.

Cricket rule inside the test: an odd number of runs swaps the batters' ends. After a FOUR and a
single, the third ball is bowled to Nair, not Iyer. `singleSwapsStrike` checks that.

## Step 4: read the batting card by column name (tables and test data)

The batting card is an HTML table. `battingCell("Rohan Iyer", "R")` finds the row whose first cell
is the batter's name, and the column whose heading is `R`. If someone adds a column, the test still
works, because it never counts to "the third cell".

The same CSV file as step 1 feeds the browser test, so one file holds the expected scorecard:

```csv
batter,runs,balls,strikeRate
Rohan Iyer,64,58,110.3
```

This is **data-driven testing**: one test method, many rows of data, one report line per row.

## Step 5: choose from a drop-down

```java
new Select(driver.findElement(TEAM)).selectByVisibleText("Mumbai Mavericks");
```

`Select` works with a real HTML `<select>`. The test then checks the squad list has five players,
includes Sanjay Pillai and does not include Rohan Iyer.

## Step 6: hide the locators in a page object

All the locators live in one class,
[`ScoreboardPage.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson00_cricket_worked_example/ScoreboardPage.java).
The test speaks cricket, not HTML:

```java
scoreboard.bowlNextBall().bowlNextBall().bowlNextBall();
assertThat(scoreboard.score()).isEqualTo("CHE 187/3");
```

If the page's HTML changes, one class changes, not every test. That is the **page object** pattern,
the base of almost every Selenium framework.

## Break it on purpose

Each change below should make exactly one test fail. Make it, run the tests, read the failure,
then put it back.

1. In the CSV file, change Rohan Iyer's runs from 64 to 65.
2. In `ScoreboardPage`, delete the two `wait.until` lines in `bowlNextBall()`.
3. In the page's script, change the first ball of the over from `4` to `6`.

## What you used, and where it is taught

| Step | Idea | Chapter |
| --- | --- | --- |
| 1 | A test without a browser, test data from a file | [Chapter 4](04-framework-skills.md) |
| 2 | Locators | [Chapter 1](01-first-steps.md) |
| 3 | Explicit waits | [Chapter 1](01-first-steps.md) |
| 4 | Tables, data-driven tests | [Chapter 3](03-real-pages.md), [Chapter 4](04-framework-skills.md) |
| 5 | Drop-downs | [Chapter 3](03-real-pages.md) |
| 6 | Page objects | [Chapter 4](04-framework-skills.md) |
