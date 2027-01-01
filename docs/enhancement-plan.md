# Enhancement plan

Where this repository stands, and what to improve next, in order. The same page is in each of
these learning repositories. Tick items off in the pull request that does them.

## Where it stands (January 2027)

| Area | State |
| --- | --- |
| Topics | 27 numbered topics and 98 classic programs, all run in CI on local practice pages |
| Browsers | Chrome, Firefox and Edge on every change; Opera and Safari in their own jobs; a Docker Grid |
| Beginner docs | [Start here](learning/start-here.md), [learning order](learning/README.md), six chapters, a [cricket worked example](learning/worked-example-cricket.md), [glossary](learning/glossary.md), [cheat sheet](cheat-sheet.md) |
| Architecture | [Three diagrams](architecture.md): the parts, one test run, CI |
| Interview prep | [interview-prep.md](interview-prep.md), plus a quiz in every chapter |
| CI | Build and tests, cross-browser, classic programs, Grid, docs check, security scan, test summary |

## Done in the beginner-kit pull request

- [x] Beginner chapters that follow one [template](learning/chapter-template.md), with a cricket comparison for every idea
- [x] A worked example on a live cricket scoreboard: page, CSV data, page object and tests (`lesson00_cricket_worked_example`)
- [x] Start here, learning order with Read, Run, Try and Check, glossary and cheat sheet
- [x] Architecture page with Mermaid diagrams
- [x] Docs check workflow: Markdown, links and diagrams
- [x] Security workflow: CodeQL for Java and the workflows, a secret scan of new commits, a review of new dependencies
- [x] A test summary on every CI run's page

## Next, in order

1. **Allure report with screenshots on the failed step.** Surefire's report lists failures; Allure
   shows the steps and the screenshot beside them. Publish it from CI as an artifact.
2. **More cricket pages for later topics.** A fantasy-team form (topic 12: forms and validation), a
   points table with sorting and paging (topics 11 and 26), and a player-profile page in a frame
   (topic 6), each with a page object.
3. **A cloud Grid example** (LambdaTest or BrowserStack) driven only by CI secrets, skipped when the
   secrets are missing. The [LambdaTest repository](https://github.com/logeshlodi/learn-selenium-lambdatest-cloud)
   already shows the setup.
4. **Flaky-test report.** Re-run failures once in CI and list the tests that passed only on the
   re-run, so flaky tests are fixed instead of hidden.
5. **Accessibility in every page object.** Run the axe scan from topic 21 after each page object's
   `open()` in a nightly job, not only in topic 21.
6. **A chapter on debugging a failed CI run:** reading the summary, downloading the artifacts,
   opening the screenshot and re-running one test locally.

## Not planned

- Moving the examples to public demo sites: local pages keep every run repeatable.
- PageFactory as the main page-object style: topic 17 explains why plain `By` fields are clearer.
