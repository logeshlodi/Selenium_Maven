# Setup and troubleshooting

## Step-by-step setup

1. Install a **JDK 25** (Eclipse Temurin is a good default) and check `java -version`.
2. Install **Chrome** (or Firefox or Edge). Nothing else: Selenium Manager downloads the matching driver
   the first time a test starts a browser, and caches it in `~/.cache/selenium`.
3. Clone the repository and open a terminal in the `Selenium_Maven` folder.
4. Run `./mvnw verify` (Windows: `mvnw.cmd verify`). The first run downloads Maven and the libraries.

## Commands

| What | Command |
| --- | --- |
| Build and run every test | `./mvnw verify` |
| No browser on this machine | `./mvnw verify -Pno-browser` |
| Watch the tests | `./mvnw test -Dheadless=false` |
| Another browser | `./mvnw test -Dbrowser=firefox` |
| The topic 1 program | `./mvnw -q test-compile exec:java -Dheadless=false` |
| HTML report | `./mvnw verify surefire-report:report-only` then open `target/reports/surefire.html` |
| Dependency updates available | `./mvnw versions:display-dependency-updates` |

## IDE configuration

**IntelliJ IDEA**
1. File > Open > select `Selenium_Maven/pom.xml` > Open as Project.
2. File > Project Structure > SDK: 25.
3. Run a test with the green arrow. To watch the browser, edit the run configuration and add `-Dheadless=false` to VM options.

**Eclipse**
1. File > Import > Maven > Existing Maven Projects > choose `Selenium_Maven`.
2. Window > Preferences > Java > Installed JREs: add a JDK 25 and tick it.
3. Right-click a test class > Run As > JUnit Test. Add `-Dheadless=false` under Run Configurations > Arguments > VM arguments.

The old `.project`, `.classpath` and `.settings` files are no longer committed: Eclipse makes them from the pom.

**VS Code**
1. Install the recommended extensions (VS Code offers them from `.vscode/extensions.json`).
2. Open the `Selenium_Maven` folder; run tests from the Testing view.

## CI execution

GitHub Actions runs `.github/workflows/ci.yml` on every push and pull request. Each job uploads its
Surefire reports and any screenshots as artifacts: open the run, scroll to Artifacts, download, unzip.

On Jenkins or Azure DevOps the same commands work: `./mvnw -B -ntp verify`, then publish
`Selenium_Maven/target/surefire-reports/*.xml` as JUnit results. Agents need a JDK 25 and a browser
(or a Grid via `SELENIUM_REMOTE_URL`).

## Docker execution

```bash
cd Selenium_Maven
docker compose up -d                       # hub on :4444, one Chrome and one Firefox node
SELENIUM_REMOTE_URL=http://localhost:4444 ./mvnw test -Dgroups=remote
SELENIUM_REMOTE_URL=http://localhost:4444 ./mvnw test -Dgroups=remote -Dbrowser=firefox
docker compose down
```

The Grid console is at http://localhost:4444/ui. Each node image also has a live view (noVNC) if you
publish port 7900; the password is `secret`.

## Troubleshooting

| Symptom | Cause and fix |
| --- | --- |
| `Java 25 or newer is required` | `JAVA_HOME` points to an older JDK. Point it to JDK 25. |
| `SessionNotCreatedException ... only supports Chrome version` | An old driver is on the `PATH` or set with `webdriver.chrome.driver`. Remove it; Selenium Manager picks the right one. |
| Selenium Manager cannot download a driver | No internet or a company proxy. Set `HTTPS_PROXY`, or put the driver on the `PATH`, or use a Grid. |
| Tests pass headless but fail visible (or the reverse) | Window size: the factory sets 1280x900. Responsive pages change layout at other sizes. |
| `NoSuchElementException` | Wrong locator, element in an iframe (topic 6), in a shadow root (topic 10), or not loaded yet (topic 4). |
| `StaleElementReferenceException` | The page re-rendered after you found the element. Find it again, or wait with `.ignoring(StaleElementReferenceException.class)`. |
| `ElementClickInterceptedException` | Something covers the element (a banner, a spinner). Wait for it to go, or scroll. |
| `MoveTargetOutOfBoundsException` | The element is outside the window. Scroll first (topic 9). |
| `UnhandledAlertException` | An alert is open (topic 8). Accept or dismiss it first. |
| Grid tests are skipped | `SELENIUM_REMOTE_URL` is not set. That is intended on a laptop. |
| A test hangs | The timeout in `junit-platform.properties` stops it after 2 minutes. Check for a missing wait condition. |
| `I/O error reading dependency state ... target/classes` warning | Harmless: all code is test code, so there is no `target/classes` folder. |
| Windows: `'mvnw' is not recognized` | Use `mvnw.cmd`, or `.\mvnw.cmd` in PowerShell. |
