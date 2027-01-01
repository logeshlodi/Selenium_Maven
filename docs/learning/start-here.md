# Start here

This repository has 27 topics and about 100 extra example programs. Nobody needs all of it on day
one. Find the line that sounds like you, and follow it.

| You are | Start with | Then | Skip for now |
| --- | --- | --- | --- |
| A school or college student | [Start from zero](00-start-from-zero.md) | The [worked example](worked-example-cricket.md), then steps 1 and 2 | Grid, BiDi, visual checks, classic programs |
| A fresher in your first testing job | The [worked example](worked-example-cricket.md) | Steps 1 to 4 | Step 5's browser features; classic programs |
| A manual tester moving to automation | [Start from zero](00-start-from-zero.md), the part on manual and automated testing | The worked example's "test it by hand first", then steps 1 to 4 | Parallel runs and Grid until step 4 works |
| An automation engineer | The [architecture](../architecture.md) and the [cheat sheet](../cheat-sheet.md) | Steps 4 and 5, then [interview prep](../interview-prep.md) | Step 0 |
| Preparing for an interview | [Interview prep](../interview-prep.md) | Each chapter's quiz and "common mistake" | Nothing: read the mistakes in every chapter |

## What you need

- Java 25 and a browser (Chrome, Firefox or Edge). See [Setup](../setup-and-troubleshooting.md).
- Nothing else: `./mvnw` downloads Maven and the libraries, and Selenium Manager finds the browser driver.
- No internet needed for the tests themselves: every practice page is in `src/test/resources/site`.

## Your first ten minutes

```bash
git clone https://github.com/logeshlodi/learn-selenium-java.git
cd learn-selenium-java
./mvnw test -Psmoke                 # a few important tests, a couple of minutes the first time
./mvnw -q test-compile exec:java -Dheadless=false   # watch the first script open a browser
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

Then go to the [learning order](README.md).

## Keep these open beside you

- The [glossary](glossary.md), for any word you do not know.
- The [cheat sheet](../cheat-sheet.md), for commands and code you type often.
