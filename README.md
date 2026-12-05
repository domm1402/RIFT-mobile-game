# RIFT — Survive the Shift

A mobile-first, portrait arcade game built with vanilla HTML5 Canvas and JavaScript. No framework, build step, external assets, account, or network connection is required to play.

## Play it
Open [index.html](./index.html) in a modern browser. For the install prompt / offline support, serve the repository over HTTPS (GitHub Pages works well), then open it in Chrome on Android and choose **Install app** or **Add to Home screen**.

## Controls
- Tap the **left half** of the screen to move to the inner orbit.
- Tap the **right half** to move to the outer orbit.
- Keyboard: left/right arrows or A/D.
- Avoid neon gates and collect golden shards.
- The score increases with survival time; your personal best is saved locally.

## Features
- Responsive portrait layout and safe-area support
- Canvas-rendered neon arena, particles, glow and animated background
- Two-orbit lane switching and procedural obstacle / shard spawns
- Gradually increasing difficulty
- Local best score, sound effects and native share-sheet support
- PWA manifest, app icon and service-worker offline cache

## GitHub Pages
1. Open repository **Settings → Pages**.
2. Under **Build and deployment**, choose **Deploy from a branch**.
3. Select **main** and **/(root)**, then Save.
4. Wait for the Pages deployment and open the URL on your Android phone.

## Android app
This repository is a PWA-ready web game, not a signed APK/AAB. It can be installed from Chrome after hosting over HTTPS. A native Play Store release would require Android packaging/signing and testing on real devices.

## TikTok launch concept
Hook: “I made a one-tap arcade game. Can you beat 30 seconds?”
Record a vertical screen capture showing a near miss, a shard pickup, then the run-ending score. Invite viewers to post their best score. Avoid claiming global leaderboards until one is implemented.
