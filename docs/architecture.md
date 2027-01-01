# Architecture

How the parts of this repository fit together, what happens when one test runs, and what CI does
with every change. The same three diagrams are in each of these learning repositories, so you can
compare them. Words you do not know are in the [glossary](learning/glossary.md).

## 1. The parts

Everything is test code under `src/test`. Arrows show who uses whom.

```mermaid
flowchart TB
  subgraph Tests[Tests: one package per topic]
    L0[lesson00_cricket_worked_example]
    L[lesson01 ... lesson27]
    C[classic: 98 main programs]
  end
  subgraph Support[support: shared by every test]
    BT["@BrowserTest"]
    BE[BrowserExtension<br/>gives each test a browser, screenshots on failure, always quits]
    BR[Browser<br/>Chrome, Firefox or Edge, headless or visible]
    SE[Settings<br/>-Dbrowser, -Dheadless, environment variables]
    PS[PracticeSite<br/>serves the practice pages on 127.0.0.1]
  end
  subgraph Resources[src/test/resources]
    SITE[site: practice pages]
    DATA[data: CSV test data]
  end
  L0 & L --> BT --> BE
  BE --> BR --> SE
  BE --> PS --> SITE
  L0 & L --> DATA
  C --> SITE
  BR --> SM[Selenium Manager] --> DRV[Browser driver] --> B[Real browser]
  L --> G[(Selenium Grid<br/>topic 20, optional)]
```

Three decisions hold it together:

- **Local practice pages.** The tests never need a public demo site, so they give the same result on
  every laptop and every CI run. `PracticeSite` serves them with the JDK's own HTTP server.
- **One browser per test.** `BrowserExtension` starts a fresh browser for each test and quits it
  afterwards, even on failure. Tests cannot disturb each other, which is what makes parallel runs safe.
- **No base class.** A test asks for `WebDriver driver` or `PracticeSite site` as a parameter and
  JUnit fills it in.

## 2. What happens when one test runs

The worked example's "a FOUR off the next ball" test, from start to finish.

```mermaid
sequenceDiagram
  autonumber
  participant J as JUnit
  participant X as BrowserExtension
  participant T as CricketScoreboardTest
  participant P as ScoreboardPage
  participant W as WebDriver and browser
  participant S as PracticeSite
  J->>X: the test needs WebDriver and PracticeSite
  X->>S: start once for the whole run (free port)
  X->>W: start a browser for this test
  J->>T: @BeforeEach open(driver, site)
  T->>P: open("http://127.0.0.1:port/cricket-scoreboard.html")
  P->>W: get(url), wait for the score
  J->>T: @Test nextBallIsAFour()
  T->>P: bowlNextBall()
  P->>W: click, then wait until the overs change
  T->>P: score(), battingCell("Rohan Iyer", "R")
  T->>T: assertThat(...) pass or fail
  alt the test failed
    X->>W: screenshot into target/screenshots
  end
  X->>W: quit the browser
  J->>J: write target/surefire-reports
```

## 3. What CI does with every change

[`.github/workflows`](../.github/workflows) runs on every pull request and every push to `main`.

```mermaid
flowchart LR
  PR[Pull request or push] --> CI
  PR --> DOCS[Docs check<br/>links, Markdown, diagrams]
  PR --> SEC[Security<br/>CodeQL, secrets in new commits,<br/>new dependencies]
  subgraph CI[CI workflow]
    V[verify: Ubuntu and Windows<br/>every test on Chrome] --> SUM[Test summary on the run page]
    XB[cross-browser: Firefox and Edge]
    CD[classic desktop programs<br/>virtual screen]
    OP[Opera]
    GR[remote: tests on a Docker Grid]
  end
  CI --> ART[Reports and screenshots<br/>as downloadable artifacts]
  W[Weekly, Monday] --> LIVE[classic programs on the live sites<br/>not blocking]
  W --> SF[Safari program on macOS<br/>not blocking]
  DB[Dependabot, weekly] --> PR
```

- **Blocking checks** must be green before a pull request is merged: verify, cross-browser, the
  classic desktop and Opera jobs, the Grid job, the docs check and security.
- **Not blocking:** the weekly run on live public sites, which can be down or changed for reasons
  that have nothing to do with this code, and the weekly Safari program on macOS.
- Every run shows a short test summary (passed, failed, skipped) on its page, and keeps the reports
  and screenshots as artifacts for a few weeks.

## See also

- [Learning order](learning/README.md) and [start here](learning/start-here.md)
- [Enhancement plan](enhancement-plan.md): what to improve next
- [Enterprise notes](enterprise-notes.md): how a company would run this at scale
