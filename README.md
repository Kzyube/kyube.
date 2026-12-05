<img src="docs/media/kyube-wordmark.png" width="180" alt="kyube.">

# kyube. for Android

kyube. is an enhanced version of [Artefact](https://github.com/Chethan616/Artefact) for reading PDFs, marking up documents, and keeping notes on your phone. Open a class handout, underline the part you need for Friday, and jot down a question while it’s fresh. It all works offline.

**Clean mode** keeps lists, cards, and settings solid and easy to read. Prefer a little more glass? Choose **Liquid Glass** in Settings. Either appearance works with a light theme, a dark theme, or your phone’s system setting.

[Browse releases](https://github.com/Kzyube/kyube./releases) · [Build it yourself](#build-it-yourself) · [Privacy](PRIVACY.md)

## A look inside

| Read a PDF | Pick a tool | Keep a list |
| :---: | :---: | :---: |
| <img src="docs/media/04-pdf-viewer.png" width="210" alt="A PDF page with the annotation toolbar along the bottom"> | <img src="docs/media/05-tools.png" width="210" alt="Tools for scanning, signing, and combining documents"> | <img src="docs/media/02-shopping-list.png" width="210" alt="A shopping list with two items checked off"> |

## Things to try

- **Take just the pages you need.** Open a long PDF, pick the pages for this week’s reading, and extract them into a smaller file to share.
- **Turn a paper form into a PDF.** Scan it with the camera, straighten the crop, fill in the details, and add your signature.
- **Check an attachment without losing your place.** Quick Preview opens a document over the app that sent it. Close the preview to go back to your conversation. [How Quick Preview works](docs/quick-preview.md)
- **Keep a rough draft on your desk.** Start with a voice memo or a checklist. When you need a document, you can edit a Word paragraph or update a spreadsheet from the same app.

Your files are processed on your device. Kyube has no Android internet permission. When you share a finished document, you choose which app receives it.

## Build it yourself

Kyube runs on **Android 10 or newer**. To build from this checkout, use JDK 21, Android SDK Platform 37, NDK `29.0.14206865`, and rustup. Set `ANDROID_HOME` to your SDK directory, then run these commands from the repository root.

```sh
cd engine
rustup toolchain install
cargo install cargo-ndk --version 4.1.2 --locked
cd ../android
./gradlew assembleDebug testDebugUnitTest
```

The debug APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`. For the Android build used in CI, see the [build workflow](.github/workflows/ci.yml).

## Around the project

Found a PDF that opens strangely? Include your Android version, the steps that triggered the problem, and a sample file you’re comfortable sharing. [Contributing](CONTRIBUTING.md) · [Report a security issue](SECURITY.md)

[![Star history for the kyube. repository](https://api.star-history.com/svg?repos=Kzyube%2Fkyube.&type=Date)](https://www.star-history.com/#Kzyube/kyube.&Date)

Kyube is available under the [MIT](LICENSE-MIT) or [Apache 2.0](LICENSE-APACHE) license. The original authors, libraries, and their licenses are listed in [Credits](ATTRIBUTION.md) and [NOTICE](NOTICE).
