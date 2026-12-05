# RIFT — Native Android Arcade Game

RIFT's Android app is being rebuilt as a **native Kotlin game**. The Android gameplay is rendered with Android Canvas and uses native touch input, local preferences and Android audio tones. It does not embed the HTML game in a WebView.

The repository also retains the original browser/PWA prototype in the root files; those files are not used by the native Android release workflow.

## Native Android gameplay

- Two-lane endless survival with tap-to-switch controls
- Procedurally spawned rotating gate hazards
- Shard pickups, combo scoring, shield and time-dilation power-ups
- Six unlockable cosmetic colour skins and persistent shard wallet
- Main menu, daily-run entry point, pause, results, hangar and settings screens
- Local best score and run count
- Sound and reduced-motion settings
- Portrait immersive Android presentation

The current native implementation is an initial playable foundation. It still needs device testing, expanded content, richer original art/audio, and further balancing before it should be described as a finished commercial release. The daily entry point currently uses the same procedural survival rules; it is not a server-verified daily leaderboard.

## Build the native Android app

The GitHub Actions workflow **Native Kotlin Android Release** builds the optimized Android release variant from the Kotlin project under `app/`.

1. Open the repository's **Actions** tab.
2. Select **Native Kotlin Android Release**.
3. Run the workflow, or let it run after a native Android source change.
4. Open the completed run and download the `RIFT-Native-Kotlin-Release` artifact.

### Release signing

For a properly signed, installable release, configure these repository Actions secrets using a keystore you create and keep backed up:

- `RIFT_KEYSTORE_BASE64` — Base64 encoding of your `.jks` or `.keystore` file
- `RIFT_KEYSTORE_PASSWORD`
- `RIFT_KEY_ALIAS`
- `RIFT_KEY_PASSWORD`

Do not commit the keystore or paste its passwords into source code. Without these secrets, Actions can compile an **unsigned release APK**, but Android will not install it until it is signed. The signing key must be retained securely for future updates and Play Store publishing.

## Browser prototype

The root `index.html`, `game.js`, `style.css` and PWA files remain available as a separate browser prototype. They are not part of the native Android app.
