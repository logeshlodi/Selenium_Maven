# Contributing

Thank you for helping improve this learning repository. Every example is a test that runs and teaches one idea.

## Ground rules

- **Put a test in the package for its topic** (`lesson01_first_script` … `lesson24_browser_features`), and explain the
  idea in its Javadoc: what it shows and why.
- **One idea per test class.** Keep examples small; do not add a framework to show a single method.
- **Tests must pass on Chrome, Firefox and Edge.** CI runs all three.
- **No `Thread.sleep` to wait for a page.** Use an explicit wait.
- **No public demo sites in the default build.** Add a page to `src/test/resources/site` and link it from
  `index.html`. Only the Grid example uses a public page (Selenium's own test form).
- **No secrets.** Read keys and URLs from system properties or environment variables (`support/Settings`).
- **Names:** packages are lowercase (`lessonNN_topic`, or a short topic such as `waits` for classic programs);
  classes are PascalCase and end in their role (`...Test` for a test, `...Example` for a `main()` program,
  `...Page` for a page object), which also keeps Surefire's test list right; variables say what they hold.
- **Classic programs** (`io.github.logeshlodi.selenium.classic`) are plain `main()` programs kept as a second way to do
  a topic. Open the page with `Classic.page("classic/<site>/<page>.html", "<live URL>")` (add the local copy
  under `src/test/resources/site/classic/`), start the browser with `Classic.chromeOptions()` (or Firefox/Edge),
  check the result with `Classic.check`, and write files under `target/`. `ClassicProgramsRunTest` finds and
  runs it in CI by itself; raise its count of programs, mark Robot or clipboard programs `@NeedsDesktop`, and
  map the program in `docs/classic-examples.md`.

## Before you open a pull request

1. `./mvnw verify` passes (use `-Pno-browser` if you have no browser; CI runs the browser tests).
2. No new compiler warnings (`-Xlint:all` is on).
3. New topics are listed in README and `docs/learning-roadmap.md`, with interview questions in `docs/interview-prep.md`.
4. `CHANGELOG.md` mentions anything a learner would notice.

## Commit messages

Say what changed and why, in the present tense: "Wait for the message instead of sleeping".
