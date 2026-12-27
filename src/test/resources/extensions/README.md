# Practice Chrome extensions

Two tiny Manifest V3 extensions written for this repository, so the extension lessons
(`classic.advanceSeleniumExamples.AutomateWeatherApp` and `ChromeExtDictionary`) run anywhere,
CI included, without downloading other people's extensions from the Chrome Web Store.

| Folder | Pages | What the program checks |
| --- | --- | --- |
| `weather-panel/` | `popup.html` | the popup shows a default place; after a search it shows the place you typed and its reading |
| `word-lookup/` | `popup.html`, `options.html` | the popup looks a word up; the options page switches the language (saved with `chrome.storage`); the next lookup uses it |

Both work offline: the readings and definitions are a few sample entries inside the extension
(`data.js`), not a live service.

Load one by hand: `chrome://extensions`, turn on Developer mode, "Load unpacked", pick the folder,
then click the extension's icon. The programs load them with Selenium's
`driver.installWebExtension(path)` (WebDriver BiDi), the way that works on current Chrome.
