// YouTube Auto Skip Ad Button
// Clicks the "Skip" button when YouTube shows it. Does nothing about ads that
// have no skip button (those must play to the end / until the skip button appears).

(() => {
  "use strict";

  // YouTube renames these classes now and then; keep the list easy to extend.
  const SKIP_SELECTORS = [
    ".ytp-skip-ad-button",
    ".ytp-ad-skip-button",
    ".ytp-ad-skip-button-modern",
    ".ytp-ad-skip-button-container button",
    ".videoAdUiSkipButton", // legacy / mobile web
  ];
  // Banner-style overlay ads that sit on top of the video.
  const OVERLAY_CLOSE_SELECTORS = [
    ".ytp-ad-overlay-close-button",
    ".ytp-ad-overlay-close-container",
  ];

  let enabled = true;
  let skipped = 0;

  const isVisible = (el) => {
    if (!el || !el.isConnected) return false;
    const style = getComputedStyle(el);
    if (style.display === "none" || style.visibility === "hidden") return false;
    const r = el.getBoundingClientRect();
    return r.width > 0 && r.height > 0;
  };

  const findFirst = (selectors) => {
    for (const sel of selectors) {
      for (const el of document.querySelectorAll(sel)) {
        if (isVisible(el)) return el;
      }
    }
    return null;
  };

  // Plain .click() works on most builds; the pointer sequence is a fallback for
  // builds whose handler listens for pointer/mouse events instead.
  const press = (el) => {
    const opts = { bubbles: true, cancelable: true, view: window };
    for (const type of ["pointerdown", "mousedown", "pointerup", "mouseup"]) {
      el.dispatchEvent(new MouseEvent(type, opts));
    }
    el.click();
  };

  const tick = () => {
    if (!enabled) return;

    const skipBtn = findFirst(SKIP_SELECTORS);
    if (skipBtn) {
      press(skipBtn);
      skipped++;
      try {
        chrome.storage.local.set({ skipCount: skipped });
      } catch (_) {}
      return;
    }

    const closeBtn = findFirst(OVERLAY_CLOSE_SELECTORS);
    if (closeBtn) press(closeBtn);
  };

  // React quickly to DOM changes, and keep a slow timer as a safety net because
  // the skip button usually just flips from disabled to enabled in place.
  let scheduled = false;
  const schedule = () => {
    if (scheduled) return;
    scheduled = true;
    requestAnimationFrame(() => {
      scheduled = false;
      tick();
    });
  };
  new MutationObserver(schedule).observe(document.documentElement, {
    childList: true,
    subtree: true,
    attributes: true,
    attributeFilter: ["class", "style", "hidden", "disabled"],
  });
  setInterval(tick, 500);

  // Settings (toggle lives in the popup).
  try {
    chrome.storage.local.get({ enabled: true, skipCount: 0 }, (v) => {
      enabled = v.enabled;
      skipped = v.skipCount;
    });
    chrome.storage.onChanged.addListener((changes, area) => {
      if (area === "local" && changes.enabled) enabled = changes.enabled.newValue;
    });
  } catch (_) {}
})();
