<img src="docs/media/kyube-wordmark.png" width="180" alt="kyube.">

# kyube. for Android

kyube. builds on [Artefact](https://github.com/Chethan616/Artefact) for the work that happens *after* you open a PDF. Turn the lines you highlighted into study notes, sign a form with a typed signature, or put a QR code on a handout before you send it to print. You can do all three offline.

**Clean mode** keeps lists, cards, and settings solid and easy to read. Prefer a little more glass? Choose **Liquid Glass** in Settings. Either appearance works with a light theme, a dark theme, or your phone’s system setting.

[Browse releases](https://github.com/Kzyube/kyube./releases) · [Build it yourself](#build-it-yourself) · [Privacy](PRIVACY.md)

## A look inside

| Read a PDF | Pick a tool | Keep a list |
| :---: | :---: | :---: |
| <img src="docs/media/04-pdf-viewer.png" width="210" alt="A PDF page with the annotation toolbar along the bottom"> | <img src="docs/media/05-tools.png" width="210" alt="Tools for scanning, signing, and combining documents"> | <img src="docs/media/02-shopping-list.png" width="210" alt="A shopping list with two items checked off"> |

## Why choose Kyube?

**For reading papers:** Keep two PDFs open and switch between them with the numbered button. Each keeps its page, zoom, and edits. When you finish reading, export highlights and underlines by page as plain text or Markdown. Include your margin notes when you want the context. If a diagram says it better, copy the page as an image.

**For forms and paperwork:** Scan a paper form, straighten the crop, then draw your signature or type it in one of three styles. Split a long PDF into smaller files or extract just the pages someone needs. For scanned Serbian documents, import the Cyrillic or Latin model and make the text searchable offline. [Serbian OCR guide](docs/serbian-ocr.md)

**For handouts and inventory labels:** Open **Tools → QR & barcodes**. Make a QR code for a link or text, a Code 128 inventory label, or an EAN-13 product barcode. Choose colors and a size, then add a logo if you like. Kyube decodes the finished artwork and checks it against your input before offering the export. Save it as a PNG, or place it in the center of a page in a new PDF copy.

**For everyday use:** Put Folders immediately after All in your Home categories, or put Scan QR beside the create button. After a scan, choose whether to keep the result in local history. You can also open a scanned web link or copy the text straight from the result.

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
