# Chapter 3: real pages (topics 11 to 15)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Beginner
- **You need first:** [Chapter 2](02-interactions.md)
- **By the end you can:** read tables, fill forms, upload and download files, take screenshots and use cookies

## The big picture

```mermaid
flowchart LR
  subgraph Read[What the test reads]
    T[Tables<br/>topic 11]
    SS[Screenshots<br/>topic 14]
  end
  subgraph Write[What the test puts in]
    F[Forms and drop-downs<br/>topic 12]
    U[Files: upload and download<br/>topic 13]
    C[Cookies<br/>topic 15]
  end
  F --> Page((The page))
  U --> Page
  C --> Page
  Page --> T
  Page --> SS
```

## Idea: tables (topic 11)

### What it is

An HTML table is rows (`<tr>`) of cells (`<td>`), with headings (`<th>`) at the top.

### Why we need it

Orders, invoices, users and search results are usually tables. Tests must find the right row and
read the right cell.

### Cricket comparison

The batting card. You find a batter by name, then read across to the "R" column for runs. You do
not count "fourth row, third column", because the batting order changes every match.

### In this repository

[`TablesTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson11_tables/TablesTest.java)
with the helper [`HtmlTable.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson11_tables/HtmlTable.java):
`rowsByColumnName`, `actionInRow` (click the button in the row that holds some text) and `sorting`.
The [worked example](worked-example-cricket.md#step-4-read-the-batting-card-by-column-name-tables-and-test-data)
reads the batting card the same way.

### Common mistake

Locating a cell by position (`//tr[3]/td[2]`). Find the row by its content and the column by its heading.

## Idea: forms and drop-downs (topic 12)

### What it is

Text fields, check boxes, radio buttons and drop-downs. `Select` drives a real HTML `<select>`:
by visible text, by value or by index.

### Why we need it

Sign-ups, searches, checkouts and settings are all forms. Most bugs users meet are in forms.

### Cricket comparison

Filling in the team sheet before the toss: eleven names, the captain ticked, the wicket-keeper
chosen. One mistake on the sheet and the wrong team walks out.

### In this repository

[`FormsTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson12_forms/FormsTest.java)
on [`form.html`](../../src/test/resources/site/form.html): `fillAndSubmit`, `selectOptions`,
`requiredField` (the form refuses to submit) and `setValue`.

### Common mistake

Clicking a check box without checking it first. `click()` toggles, so a box that was already ticked
becomes unticked. Check `isSelected()` before you click.

## Idea: files (topic 13)

### What it is

Upload: type the file's full path into the `<input type="file">`. Download: tell the browser where
to save, then check the file arrived.

### Why we need it

Reports, invoices, photos and CSV imports are everyday features. The operating system's file
dialog cannot be driven by Selenium, so tests go around it.

### Cricket comparison

Handing the match ball to the umpire at the start and getting it back at the end. You do not walk
to the factory for a new ball; the ball is passed straight across.

### In this repository

[`FileUploadDownloadTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson13_files/FileUploadDownloadTest.java)
on [`files.html`](../../src/test/resources/site/files.html): `upload`, `downloadLinkWithHttp`
(fetch the link's file with plain HTTP) and `browserDownload` (let the browser save it).

### Common mistake

Clicking the upload button, which opens the operating system's dialog and hangs the test. Use
`sendKeys(path)` on the file input instead.

## Idea: screenshots (topic 14)

### What it is

A picture of the window, one element, or the whole long page, saved as a PNG file.

### Why we need it

When a test fails at night, a screenshot shows in one second what the page looked like.

### Cricket comparison

The photo-finish frame of a run-out: one picture settles what happened at that moment.

### In this repository

[`ScreenshotsTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson14_screenshots/ScreenshotsTest.java):
`windowScreenshot`, `elementScreenshot` and `fullPageScreenshot` (the whole long page, not just what fits on the screen). The
[`BrowserExtension`](../../src/test/java/io/github/logeshlodi/selenium/support/BrowserExtension.java)
takes one by itself when any test fails, into `target/screenshots`.

### Common mistake

Taking screenshots after every step. Reports get huge and nobody opens them. Take one on failure,
and of the element you are checking.

## Idea: cookies (topic 15)

### What it is

A cookie is a small note the website stores in the browser: who is logged in, the chosen language,
what is in the cart. `driver.manage()` can add, read and delete them.

### Why we need it

Tests can skip slow steps. Log in once through the API, add the session cookie, and every test
starts already logged in.

### Cricket comparison

The accreditation pass around your neck. Show it at the gate and you walk in without answering the
same questions every day.

### In this repository

[`CookiesTest.java`](../../src/test/java/io/github/logeshlodi/selenium/lesson15_cookies/CookiesTest.java):
`addReadDelete` and `deleteAll`. A cookie belongs to one domain, so the test opens a page of that
site first.

### Common mistake

Adding a cookie before opening any page. Selenium refuses, because the browser does not yet know
which site the cookie is for.

## Try it yourself

1. Add a test to `TablesTest` that reads one cell from a column you have not used yet.
2. In `FormsTest`, change a drop-down from "select by visible text" to "select by value".
3. Make any test fail on purpose and find its screenshot in `target/screenshots`.

## Quiz

1. How do you find a cell without counting rows?
   <details><summary>Answer</summary>Find the row by a cell's text (the batter's name), and the column by the heading's text, then read the cell at that column's index.</details>
2. Why can a test not click the "Choose file" button?
   <details><summary>Answer</summary>It opens the operating system's file dialog, which Selenium cannot drive. Type the path into the file input with <code>sendKeys</code>.</details>
3. What happens if you add a cookie before opening a page?
   <details><summary>Answer</summary>Selenium throws an error: a cookie needs a domain, and the browser has none yet.</details>

## Summary

- Tables: find the row by content, the column by heading.
- `Select` drives real drop-downs; check a box's state before clicking it.
- Upload with `sendKeys(path)`, never through the file dialog.
- Screenshots on failure; cookies to skip slow log-ins.

## Next

[Chapter 4: framework skills](04-framework-skills.md). Interview questions: [interview-prep.md](../interview-prep.md).
