# Shuo · Offline travel pictures and Chinese phrases

Shuo helps Android users communicate while traveling. Point to one of 677
pictures or show a phrase in large simplified Chinese. Both modes work offline.
The interface and all 310 bundled cards support **French, English, Spanish, and
Italian**, alongside tone-marked pinyin. French is the default; your language
choice is saved on the device.

**Android 8.0+ · Version 1.0.0 · Google Play and GitHub editions**

The [1.0.0 APK on GitHub](https://github.com/tlahitte/Shuo-APK/releases/tag/v1.0.0) uses the fully offline Play edition.
It never checks for updates or installs APKs.
Open **Categories → Privacy policy** or read the [online policy](https://tlahitte.github.io/Shuo-APK/privacy/en.html) for local storage and export details.
See the [Play release checklist](docs/play/README.md) for signing, store assets,
privacy hosting and testing. The latest public GitHub release is linked below.

| Transport | No cheese | Emergencies |
| --- | --- | --- |
| ![Transport](docs/verification/0.3.0/travel.png) | ![No cheese](docs/verification/0.3.0/cheese.png) | ![Emergencies](docs/verification/0.3.0/dark.png) |

## Pictures

Open **Pictures** in the bottom bar. Browse 11 color-coded tabs or search in
your chosen language. Tap the eye to hide or show captions. To ask for a meal
without cheese, open **Food** and tap the cheese picture. A red circle and slash
appear on the tile. Tap again to undo. You can mark several pictures at once.
Leaving Pictures clears the marks and keeps your browsing position.

See the [picture library and artwork credits](docs/library/pictures.md).

## Features

- Search in French, English, Spanish, Italian, Chinese, pinyin, and keywords, ignoring accents and tones. Joined pinyin such as `xishoujian` also works.
- Browse categories, save favorites, and return to recently presented cards.
- Present Chinese and pinyin in large type, reveal translations when needed, or
  rotate a card 180° to show someone across the table. The screen stays awake while presenting.
- Create, edit, and delete phrases; customize category names, order, icons, and colors.
- Choose your language, light/dark/system appearance, and Chinese text size. Menus, category labels, card translations, accessibility labels, and messages follow the selected language.
- Import and export your library as JSON through Android's file picker.
- In the optional `github` flavor, check for updates and install signed APKs with Android confirmation.

The starter library contains **310 short phrases in ten categories**. Three cards
start in favorites; history records actual use. The supplied French/Chinese/pinyin
spreadsheet is preserved in meaning, with English, Spanish, and Italian translations
added. See [library provenance and category mapping](docs/library/README.md).
Translations have received an AI review, not native human certification.

Personal cards can include all four translations. If a selected translation is
missing, that card uses French. Custom category names stay as entered. There is
no automatic translation service.

## Install the public GitHub APK

Download the signed **[Shuo 1.0.0 APK](https://github.com/tlahitte/Shuo-APK/releases/download/v1.0.0/Shuo-1.0.0-release.apk)**
and its [SHA-256 checksum](https://github.com/tlahitte/Shuo-APK/releases/download/v1.0.0/Shuo-1.0.0-release.apk.sha256)
from [GitHub Releases](https://github.com/tlahitte/Shuo-APK/releases/tag/v1.0.0).
See [release notes](docs/releases/1.0.0.md). On the build machine, release assets are
also available in `dist/`, which is excluded from Git.

If you already use 0.2.0 or 0.3.0, open **Categories → Updates** to check for the
release. You can also install the signed APK over an existing release to keep
your saved cards and preferences. After upgrading, check GitHub Releases
manually for future APKs or use Google Play when available.

1. Copy the APK to an Android 8.0 or newer phone.
2. Open it with the phone's file manager and allow installation from that app when prompted.
3. Launch **Shuo**. All phrasebook features work offline and require no runtime permissions.

With Android platform-tools installed, run from the download directory:

```sh
adb install -r Shuo-1.0.0-release.apk
adb shell am start -n com.shuo.travel/com.shuo.travel.MainActivity
```

The release uses package `com.shuo.travel` and a dedicated release signing key.
The preview (`com.shuo.travel.preview`) can remain installed alongside it and has
separate data. Export from the preview and import into the release to transfer
custom cards. A debug build uses the same package as the release but a different
key; export its data before uninstalling it to install the release.

Source repository: [tlahitte/Shuo-APK](https://github.com/tlahitte/Shuo-APK).
The repository and its releases are public. Signing keys are stored
outside the repository.

## Optional GitHub updater flavor

This section describes the optional `github` build and older 0.2.0 and 0.3.0
releases. The published 1.0.0 APK uses the `play` flavor.

Starting with 0.2.0, Shuo checks the latest stable GitHub release after the library
is ready, at most once per 24 hours on launch. This can be switched off under
**Categories → Updates**. The same section offers a manual check at any time.
A newer version is announced in the app; downloads start only after you choose
**Download**. You can cancel and retry a download. An interrupted download restarts
from the beginning; a downloaded APK stays ready while the app process is alive.

Choose **Install update** once verification finishes. Android may ask you to allow
installations from Shuo, then requires confirmation in its installer. Updates use
the same package and signing key, preserving the library, preferences and history.
Shuo 0.1.0 must first be updated manually to 0.2.0 to gain this feature.

Checks use the public GitHub API without credentials. GitHub receives normal
connection information (such as the IP address); no cards are uploaded. Network
failures do not block the phrasebook. Automatic failures stay quiet, and manual
checks show a translated error. GitHub must be reachable from the current network.

The updater accepts stable `vMAJOR.MINOR.PATCH` releases with an asset named
`Shuo-MAJOR.MINOR.PATCH-release.apk`. Each release must increase Android's
`versionCode` and use the existing signing key. Drafts and prereleases are ignored.
Before installation Shuo checks the APK size, GitHub SHA-256 digest when supplied,
package name, version name, increasing version code and matching signing
certificate. Android validates the APK again during installation. Downloads are
limited to HTTPS GitHub hosts and 150 MiB; the installer receives a temporary
read-only content URI. No GitHub token is embedded in the app.

Fork builds may override the update source with
`-PshuoUpdateRepository=owner/repository`; an empty value disables the endpoint.
Automatic checks are disabled in debug builds. The Play build excludes
this code, both updater permissions and its APK file provider at compile time.

## Build from source

Requirements: **JDK 17**, Android SDK platform **36**, build tools **36.0.0**, and
platform-tools. The included wrapper downloads Gradle 8.11.1. Initial dependency
downloads require a network connection; phrasebook features work offline.

Open this folder in Android Studio, or configure the command-line SDK:

1. Set `JAVA_HOME` to JDK 17.
2. Set `ANDROID_HOME` to the Android SDK, or create an untracked `local.properties`
   containing `sdk.dir=/absolute/path/to/android-sdk`.
3. Build a development APK:

```sh
./gradlew :app:assemblePlayDebug :app:assembleGithubDebug
```

APKs appear under `app/build/outputs/apk/<flavor>/<buildType>/`.
Both debug variants use the Android debug key and the real package ID.
Use a disposable emulator for tests. The GitHub preview installs alongside a release.

| Task | Package | Signing | Purpose |
| --- | --- | --- | --- |
| `:app:assembleGithubPreview` | `com.shuo.travel.preview` | Debug | Side-by-side preview |
| `:app:assembleGithubRelease` | `com.shuo.travel` | Original app key | Direct distribution, code 4 |
| `:app:bundlePlayRelease` | `com.shuo.travel` | Upload key | Google Play, code 5 |

### Sign a release

The GitHub build reads `SHUO_KEYSTORE`, `SHUO_STORE_PASSWORD`, `SHUO_KEY_ALIAS`
and `SHUO_KEY_PASSWORD`. The Play bundle reads `SHUO_UPLOAD_KEYSTORE` and
`SHUO_UPLOAD_PASSWORD` for alias `shuo-upload`. Keep both sets of signing
credentials outside the repository and back them up securely.

On the original build machine, use the private shell files in the sibling directory.

```sh
. ../Shuo-APK-signing/signing.env
. ../Shuo-APK-signing/play-upload.env
./gradlew :app:assembleGithubRelease :app:bundlePlayRelease :app:lintGithubRelease :app:lintPlayRelease
python3 scripts/check-play.py /path/to/bundletool-all.jar
```

Use [bundletool](https://github.com/google/bundletool/releases) for the last step.
The check validates the bundle structure, package, target, permissions, offline languages,
native alignment and updater exclusion. Check the signature separately.

- GitHub APK — `app/build/outputs/apk/github/release/app-github-release.apk`
- Play bundle — `app/build/outputs/bundle/playRelease/app-play-release.aab`

Google Play signs delivered APKs. Configure the existing app signing key in
Play Console to preserve upgrades from GitHub installs. A locally assembled
`playRelease` APK uses the upload key. For direct upgrade tests, use bundletool
to generate APKs from the AAB with the original signing key. Increase both
version codes beyond 5 for the next pair of builds, keeping Play higher.

## Develop the phrase library

The [starter JSON](app/src/main/assets/starter-library.json) is the editable example.
Exports use the same versioned envelope: `version`, `categories`, and `phrases`.
They include favorites, timestamps, and category metadata. IDs contain letters,
digits, `_`, or `-`; phrase category references must resolve within the file.

The bundled library is installed transactionally and upgraded once per library
version. New installations receive exactly 310 cards. Upgrades from 0.1.0 add the
new cards and refresh unchanged built-ins while preserving edits, deleted cards,
favorites, history, and customized categories. The three old examples without a
matching new card are retained on upgrades (313 cards before personal changes).
Subsequent launches skip reading/parsing the bundled JSON.

Exports use library format **2**, including Spanish and Italian. Imports accept
formats 1 and 2, skip existing IDs, and never overwrite local cards. Version 0.1.0
cannot read version 2 exports. Room schema 1 migrates to schema 2 without deleting
existing data.

Imports validate the full file before writing, including versions, required text,
IDs, timestamps, colors, icons, and category references. Limits are 5 MiB, 10,000
phrases, and 200 categories. Invalid imports leave the database unchanged.

Cards stay on the device. No card content is sent to GitHub, and there is no
analytics service, account, or broad storage access. Only the GitHub flavor requests
internet access for update checks and APK downloads. Automatic cloud backup and device transfer are
disabled. **Export JSON before uninstalling** or moving to another device.

## Project and validation

Built with Kotlin, Jetpack Compose/Material 3, Navigation Compose, Room, DataStore,
and an MVVM/StateFlow model. Both Room schemas are checked in under
[`app/schemas`](app/schemas). Future schema changes require explicit migrations;
destructive migration fallback is disabled.

```sh
./gradlew :app:testPlayDebugUnitTest :app:testGithubDebugUnitTest
# Run on a disposable emulator. Tests clear the installed library.
./gradlew :app:connectedPlayDebugAndroidTest
./gradlew :app:connectedGithubDebugAndroidTest
```

The 1.0.0 checks verify localized Play privacy screens and GitHub-only updates.
The shared tests cover picture captions, navigation, negation, search and
restoration. They also cover multilingual search, import/export, schema and library
migration, saved language preferences, personal-card fallback, CRUD, favorites,
history, and screen behavior in all four languages. See the [release notes](docs/releases/0.3.0.md)
and [0.3.0 screenshots](docs/verification/0.3.0). The [0.2.0 notes](docs/releases/0.2.0.md)
include earlier migration results and performance measurements.

Design references and known differences are documented in
[the Figma mapping](docs/figma-mapping.md). Screens without dedicated designs reuse
existing layouts and native controls. Some Figma variants remain unverified after
the provider's quota was reached; full visual parity is not claimed. See the
[implementation status](docs/implementation-status.md) and
[original specification](docs/implementation-plan.md) for details.

Inter, Noto Sans SC, and Lucide attribution and licenses are in
[`docs/licenses`](docs/licenses).
