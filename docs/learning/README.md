# Learning order

New here? Read [Start here](start-here.md) first: it tells you which steps to take and which to skip.

Every step has four parts, the same in each of these learning repositories:

- **Read:** the chapter or the test to read.
- **Run:** the command that shows it working. On Windows use `mvnw.cmd` instead of `./mvnw`.
- **Try:** a small change to make, then watch what happens.
- **Check:** questions to answer from memory, in the chapter's quiz and in [interview-prep.md](../interview-prep.md).

Words you do not know are in the [glossary](glossary.md). Commands you type often are in the
[cheat sheet](../cheat-sheet.md). How the parts fit together is in [architecture](../architecture.md).
The full topic list with every class is in the [learning roadmap](../learning-roadmap.md).

```mermaid
flowchart LR
  S0[0. Start from zero] --> WE[Worked example:<br/>cricket scoreboard]
  WE --> S1[1. First steps<br/>topics 1-4]
  S1 --> S2[2. Interactions<br/>topics 5-10]
  S2 --> S3[3. Real pages<br/>topics 11-15]
  S3 --> S4[4. Framework skills<br/>topics 16-20]
  S4 --> S5[5. UI and UX quality<br/>topics 21-27]
  S5 --> I[Interview prep]
```

One topic at a time is always `./mvnw test -Dtest='io.github.logeshlodi.selenium.lesson04_waits.**'`
(change the package). The `%regex[...]` commands below run a whole step at once.

| Step | Read | Run | Try | Check |
| --- | --- | --- | --- | --- |
| 0 | [Start from zero](00-start-from-zero.md) | `./mvnw test -Psmoke` | Change the expected title in `FirstScriptTest` and read the failure | [Quiz](00-start-from-zero.md#quiz) |
| WE | [Worked example: cricket scoreboard](worked-example-cricket.md) | `./mvnw test -Dtest='io.github.logeshlodi.selenium.lesson00_cricket_worked_example.**'` | The three "break it on purpose" changes | Explain each step to a friend |
| 1 | [First steps](01-first-steps.md): first script, locators, element state, waits | `./mvnw test -Dtest='%regex[.*lesson0[1-4]_.*]' -Dheadless=false` | Rewrite a locator; shorten a wait | [Quiz](01-first-steps.md#quiz), [interview topics 1-4](../interview-prep.md) |
| 2 | [Interactions](02-interactions.md): actions, frames, windows, alerts, JavaScript, Shadow DOM | `./mvnw test -Dtest='%regex[.*lesson(0[5-9]\|10)_.*]'` | Remove an `accept()` and read the error | [Quiz](02-interactions.md#quiz) |
| 3 | [Real pages](03-real-pages.md): tables, forms, files, screenshots, cookies | `./mvnw test -Dtest='%regex[.*lesson1[1-5]_.*]'` | Read a new table column | [Quiz](03-real-pages.md#quiz) |
| 4 | [Framework skills](04-framework-skills.md): data-driven, page objects, BiDi, parallel, Grid | `./mvnw test -Dtest='%regex[.*lesson(1[6-9]\|20)_.*]'` | Add a CSV row; add a page object method | [Quiz](04-framework-skills.md#quiz) |
| 5 | [UI and UX quality](05-ui-and-ux-quality.md): accessibility, responsive, visual, browser features, XPath, controls, network | `./mvnw test -Dtest='%regex[.*lesson2[1-7]_.*]'` | Add a screen width; mock an API answer | [Quiz](05-ui-and-ux-quality.md#quiz) |
| Next | [Classic examples](../classic-examples.md), [enterprise notes](../enterprise-notes.md) | `./mvnw verify` | Pick a classic program and turn it into a test | [Interview prep](../interview-prep.md) |

At about an hour a day, steps 0 to 2 take a week, and the rest another week or two.

## How to use a step

1. Read the chapter once, quickly. Then open the test it names and read it slowly: the Javadoc
   explains why, not just what.
2. Run the command with `-Dheadless=false` and watch the browser.
3. Make the "Try" change and predict what will happen before you run it.
4. Answer the quiz out loud before you open the answers.
5. Break something on purpose and fix it. A test you have broken is a test you understand.

Each chapter follows the same [chapter template](chapter-template.md).
