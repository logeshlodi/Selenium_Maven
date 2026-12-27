// Manifest V3 pages may not run inline scripts, so the popup's code lives in this file.
const locationText = document.getElementById("location");
const readingText = document.getElementById("reading");
const form = document.getElementById("search");
const city = document.getElementById("city");
const message = document.getElementById("message");

document.getElementById("search_popup_page").addEventListener("click", () => {
  form.hidden = false;
  city.focus();
});

form.addEventListener("submit", (event) => {
  event.preventDefault();
  const typed = city.value.trim();
  if (!typed) {
    message.textContent = "Type a city or ZIP code.";
    return;
  }
  const key = typed.split(",")[0].trim().toLowerCase();
  const found = SAMPLE_READINGS[key];
  locationText.textContent = found ? found.place : typed;
  readingText.textContent = found ? found.reading : "No sample reading for this place";
  message.textContent = "Showing " + locationText.textContent;
});
