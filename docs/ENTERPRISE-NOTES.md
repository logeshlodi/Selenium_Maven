# Enterprise notes

Why companies build Selenium suites the way this repository does, and when not to.

| Approach | Why enterprises use it | When not to | Where |
| --- | --- | --- | --- |
| Selenium Manager | No driver files to install, version or copy between machines and agents | Locked-down networks that block its downloads: put drivers on the `PATH` or use a Grid | `support/Browser` |
| Browser factory (Factory pattern) | One place decides how each browser starts; tests only ask for "the configured browser" | A one-browser script | `support/Browser` |
| Settings from `-D` and environment variables | The same build runs on laptops, CI and containers; secrets stay out of the code | Many settings per environment: move to a properties or YAML file per environment, still with environment overrides | `support/Settings` |
| JUnit extension instead of a BaseTest class | Composition: a test opts in with one annotation; no deep inheritance; driver per test | Teams standardised on TestNG listeners and base classes; follow the house style | `support/BrowserExtension` |
| Local practice site | Deterministic tests, no dependency on public sites, works offline and in CI | Testing a real application: point `driver.get` at its test environment instead | `support/PracticeSite` |
| Explicit waits | Stable tests on slow environments without slowing fast ones | Never replace them with sleeps | topic 4 |
| Page Object Model and components | Locators change in one place; tests read like user steps | A throwaway check or a single-page script | topic 17 |
| Data-driven tests | Many cases, one method, one report line per row | Cases that need different steps: write separate tests | topic 16 |
| WebDriver BiDi listeners | Catch console errors and JavaScript exceptions users never report | Browsers or Grids that don't support BiDi yet | topic 18 |
| Parallel execution | Shorter feedback; suites of hundreds of UI tests become usable | Tests that share accounts or data; fix isolation first | topic 19 |
| Selenium Grid / cloud | Many browsers and operating systems without local installs; parallel at scale | Small suites that run fine on the CI agent | topic 20 |

## Scalability

- One browser per test plus no shared data is what lets a suite grow from 50 to 5,000 tests: add Grid nodes, not rewrites.
- Tag tests (`smoke`, `ui`, `remote`) so pipelines can run a fast subset on every commit and everything nightly.
- Keep UI tests for user journeys; push business rules down to API and unit tests (the test pyramid).

## Maintainability

- Locators in page objects, preferably ids or `data-testid`; agree on test attributes with developers.
- Small helpers (`HtmlTable`, components) instead of a god-class "utils".
- Every flaky test is a bug: find the missing wait or shared state instead of adding retries. Use
  `surefire.rerunFailingTestsCount` only as a temporary safety net, and track which tests needed it.

## Performance impact

- Starting a browser costs about a second; a test that logs in through the UI costs more. Log in through
  an API or set a session cookie (topic 15) when the login page is not what the test is about.
- Headless browsers are faster and run on CI agents without a display.
- Full-page screenshots and BiDi listeners add a little time; use them where they add information.

## Security considerations

- No credentials in code, test data or URLs; read them from environment variables backed by CI secrets.
- Screenshots and downloads can contain personal data from the page; don't publish artifacts from real systems.
- A cloud Grid sees everything the browser sees; use test accounts and synthetic data.
- Keep Selenium and browsers current (Dependabot does the libraries); old browsers have known vulnerabilities.
