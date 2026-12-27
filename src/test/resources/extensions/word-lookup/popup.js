// Reads the language saved by the options page, then looks words up in DEFINITIONS.
const field = document.getElementById("query-field");
const result = document.getElementById("result");
const headword = result.querySelector(".headword");
const definition = result.querySelector(".definition");
const message = document.getElementById("message");
const languageText = document.getElementById("language");
let language = "en";

chrome.storage.local.get({ language: "en" }).then((saved) => {
  language = saved.language;
  languageText.textContent = LANGUAGES[language];
});

document.getElementById("lookup").addEventListener("submit", (event) => {
  event.preventDefault();
  const word = field.value.trim().toLowerCase();
  const entry = DEFINITIONS[word];
  if (!entry) {
    result.hidden = true;
    message.textContent = "No sample definition for \"" + word + "\". Try: " + Object.keys(DEFINITIONS).join(", ");
    return;
  }
  headword.textContent = word + " (" + LANGUAGES[language] + ")";
  definition.textContent = entry[language];
  message.textContent = "";
  result.hidden = false;
});
