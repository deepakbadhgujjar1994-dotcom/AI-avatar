const box = document.getElementById("enabled");
const count = document.getElementById("count");

chrome.storage.local.get({ enabled: true, skipCount: 0 }, (v) => {
  box.checked = v.enabled;
  count.textContent = v.skipCount;
});
box.addEventListener("change", () => chrome.storage.local.set({ enabled: box.checked }));
chrome.storage.onChanged.addListener((c) => {
  if (c.skipCount) count.textContent = c.skipCount.newValue;
});
