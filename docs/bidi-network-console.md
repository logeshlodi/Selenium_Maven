# Network and console checks with WebDriver BiDi (topic 27)

**What:** WebDriver BiDi is the W3C protocol that lets the browser send events to the test while
it runs, and lets the test change what the browser does. Topic 18 listened to one console message.
Topic 27 uses BiDi's `network` and `log` modules for the checks teams add to real UI suites:

- record every request and response, and fail on broken calls (4xx, 5xx);
- mock an API answer, simulate a server error, block a tracking call, rewrite a request;
- collect console errors and uncaught JavaScript exceptions, and fail the test when there are any.

**Why:** A page can look right while its API call failed, it shows stale data, or a script error
broke the next button. Network and console checks find those bugs in the same UI test, without a
proxy. Mocking lets one UI test cover the empty list, the slow or failing server and the odd data
that a shared test environment rarely gives you. BiDi is the cross-browser standard that replaces
the Chrome-only DevTools (CDP) APIs.

**How:**

1. Switch BiDi on before the browser starts: `options.enableBiDi()` (`BiDiBrowser`).
2. Open a module on the driver: `new Network(driver)` or `new LogInspector(driver)`. Both are
   `AutoCloseable`; close them (try-with-resources) to stop listening.
3. Subscribe to events (`onBeforeRequestSent`, `onResponseCompleted`, `onFetchError`,
   `onConsoleEntry`, `onJavaScriptException`). They arrive on another thread, so collect them in
   thread-safe lists and wait for them (`WebDriverWait`), never `Thread.sleep`.
4. To change traffic, add an **intercept** for a URL and a phase. Matching requests pause until the
   test answers with `provideResponse` (mock), `failRequest` (block) or `continueRequest` (go on,
   changed or not). A paused request waits forever, so every handler must answer.

| File | What it shows |
| --- | --- |
| `lesson27_bidi_network/NetworkRecorder` | requests, responses and fetch errors in thread-safe lists; `failedResponses()` |
| `lesson27_bidi_network/ConsoleGuard` | console errors and JavaScript exceptions, `assertNoErrors()` with every error in the message |
| `lesson27_bidi_network/BiDiNetworkTest` | record traffic, find a 404, mock the product API, simulate a 500, block analytics, rewrite a URL |
| `lesson27_bidi_network/ConsoleChecksTest` | a clean page passes the guard, a JavaScript error fails it |
| `src/test/resources/site/network.html` | the practice page: a product list from `fetch`, a logo, an analytics call and a missing price list |

Everything runs on the local practice site (`PracticeSite`), so no public site is involved.

## Run it

```bash
./mvnw test -Dtest='io.github.logeshlodi.selenium.lesson27_bidi_network.**'
./mvnw test -Dtest='io.github.logeshlodi.selenium.lesson27_bidi_network.**' -Dbrowser=firefox
./mvnw test -Dtest='io.github.logeshlodi.selenium.lesson27_bidi_network.**' -Dheadless=false   # watch it
```

CI runs the topic on Chrome (Linux and Windows), Firefox and Edge. `rewriteRequest` is skipped on
Firefox: there the request with a changed URL fails (December 2026). HTTP Basic logins through
BiDi's `AUTH_REQUIRED` phase are in topic 26 (`BrowserPermissionsTest`), which works in Firefox only
for the same reason.

Try it: in `network.html`, change `console.log('Loaded ...')` to `console.error(...)`. The clean
page test in `ConsoleChecksTest` now fails and names the message.

## Interview questions

- **B: What is WebDriver BiDi?** A W3C protocol over a WebSocket. Classic WebDriver is request and
  answer; with BiDi the browser also pushes events (console, network, navigation) and the test can
  change traffic. Selenium 4 supports it in Chrome, Edge and Firefox. [`BiDiBrowser`]
- **B: How do you fail a test when the page logs a JavaScript error?** Listen with `LogInspector`
  (`onJavaScriptException`, `onConsoleEntry` at level ERROR), collect the entries, and assert the
  list is empty at the end of the test. [`ConsoleGuard`]
- **B: Why check the network in a UI test?** The page can show old or cached data while its API call
  failed. A recorder catches 4xx and 5xx responses and calls that never got an answer. [`NetworkRecorder`]
- **I: How do you mock an API response with BiDi?** Add an intercept for the URL in the
  `BEFORE_REQUEST_SENT` phase; in `onBeforeRequestSent`, for blocked requests, call `provideResponse`
  with a status, headers and body. The browser never calls the server. [`BiDiNetworkTest#mockApiResponse`]
- **I: How do you test the error path of a page?** Mock a 500 for its API call, then check the page's
  message and that it logged the error. Shared test servers rarely fail on demand. [`simulateServerError`]
- **I: Why do events need thread-safe lists and waits?** BiDi events arrive on a WebSocket thread
  while the test thread runs. Use `CopyOnWriteArrayList` or a `CompletableFuture`, and wait with
  `WebDriverWait` until the event has arrived.
- **I: What happens if an intercept handler forgets to answer?** The request stays paused, the page
  hangs and the test times out. Answer every blocked request, and remove intercepts you no longer
  need (`removeIntercept`, or close the module).
- **A: BiDi vs Chrome DevTools Protocol (CDP)?** CDP is Chrome's own protocol, tied to the Chrome
  version (Selenium ships one devtools package per version). BiDi is a W3C standard for every
  browser. Use BiDi first and CDP only for what BiDi cannot do yet, such as network throttling.
- **A: BiDi vs a proxy (BrowserMob, mitmproxy)?** BiDi sees the browser's traffic without extra
  processes or certificates, and works on a Grid. A proxy also sees traffic from other clients and
  can record HAR files, but adds setup and breaks with HTTPS pinning.
- **A: How would you add console checks to a whole suite?** A JUnit extension or `@AfterEach` in the
  base test opens the guard before each test and asserts at the end, with an allow-list for known
  third-party noise, and attaches the errors to the report.

**Enterprise scenario:** checkout tests pass, but users see "Something went wrong" after paying.
The payment page calls a fraud check that sometimes returns 503, and the page swallows the error.
Add a `NetworkRecorder` to the checkout tests, fail on any 5xx from your own APIs, and add a test
that mocks the 503 to prove the page shows a retry message.

**Common mistakes:** forgetting `enableBiDi()`; reading the event list before the event arrived;
an intercept with a URL pattern so wide it pauses every image; failing the build on console
warnings from third-party scripts; leaving modules open between tests.

**Trade-offs:** mocking makes UI tests fast and deterministic, but a mocked test does not prove the
real API works, so keep API contract tests and a few end-to-end tests without mocks. Browser
support differs per command; check it in each browser you run.

### Official documentation

- [Selenium: BiDi network](https://www.selenium.dev/documentation/webdriver/bidi/w3c/network/)
- [Selenium: BiDi log](https://www.selenium.dev/documentation/webdriver/bidi/w3c/log/)
- [W3C WebDriver BiDi](https://w3c.github.io/webdriver-bidi/)
