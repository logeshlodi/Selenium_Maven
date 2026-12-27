// Saves the chosen language with chrome.storage, which the popup reads when it opens.
const selector = document.getElementById("language-selector");
const status = document.getElementById("status");

chrome.storage.local.get({ language: "en" }).then((saved) => {
  selector.value = saved.language;
});

document.getElementById("save-btn").addEventListener("click", async () => {
  await chrome.storage.local.set({ language: selector.value });
  status.textContent = "Saved: " + LANGUAGES[selector.value];
});
