# RIFT — Survive the Shift

**RIFT** is a portrait-first neon arcade survival game. Two orbit lanes, split-second switches, glowing gates and collectible shards. Built as a lightweight HTML5 game with an installable PWA shell.

## Play

- Open the hosted game in a modern browser.
- On Android Chrome, use **Install app** / **Add to Home screen** to put RIFT on your home screen.
- Once loaded, the service worker caches the game for offline play.

## Controls

- Tap the **left half** of the play area to move to the inner orbit.
- Tap the **right half** to move to the outer orbit.
- Keyboard: **← / →** or **A / D**.
- Pause: **Esc** or **Space**.
- Avoid neon gates. Collect gold shards. Survive as the game accelerates.

## What's in this build

- Complete title screen and main menu
- Endless arcade run loop with two orbit lanes
- Procedurally generated gates and shard pickups\n- Collectible shield and time-dilation power-ups\n- Shard collection combos and combo-based score bonuses
- Increasing difficulty, score, personal best and run summary
- Six unlockable colour signatures / skins
- Persistent shard wallet, unlocked skins and progress using local storage
- Achievement / medal milestones
- Daily RIFT entry point and daily best tracking
- Pause, resume, quit, share score
- Synthesized sound effects with a sound toggle
- Reduced-motion setting
- Responsive canvas rendering, particle effects, neon glow and touch controls
- PWA manifest, custom SVG app icon and offline service worker

## Run locally

Serve this directory over HTTP (service workers do not run from `file://`). For example:

```bash
python3 -m http.server 8080
```

Then open `http://localhost:8080`.

## Publish with GitHub Pages

1. Open **Settings → Pages** in this repository.
2. Under **Build and deployment**, select **Deploy from a branch**.
3. Select branch **main** and folder **/(root)**, then Save.
4. Wait for the Pages deployment, then open the published HTTPS URL on Android Chrome.

## Android packaging

This is an installable **PWA**, not a signed native APK/AAB. You can install it from Chrome after publishing over HTTPS. A Play Store release still needs Android packaging, signing, device testing and store setup. No APK is included in this repository.

## TikTok launch idea

Hook: **“I made a one-tap game that gets faster until you mess up. Can you beat 30?”**

Capture a vertical run with one near miss, a shard pickup and the final score screen. Ask viewers to comment their best score. Don't claim global leaderboards: this build saves scores locally on each device.
