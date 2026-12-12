# YouTube Auto Skip Ad Button

A Chrome / Edge / Brave extension (Manifest V3) that clicks YouTube's **Skip** button the moment it appears, and closes banner overlay ads.

## Install (unpacked)
1. Open `chrome://extensions`
2. Turn on **Developer mode**
3. Click **Load unpacked** and pick the `youtube-auto-skip` folder
4. Open YouTube. The toolbar popup has an on/off toggle and a skipped-ads counter.

## Limits
- It only presses a skip button that YouTube shows. Non-skippable ads still play.
- YouTube changes its class names from time to time. If it stops working, add the new selector to `SKIP_SELECTORS` in `content.js`.
- Automating clicks may go against YouTube's Terms of Service. Use at your own discretion.
