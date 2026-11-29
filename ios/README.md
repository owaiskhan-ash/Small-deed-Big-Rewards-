# Small Deeds, Big Rewards for iPhone

A native SwiftUI reader for iOS 16 and later. All 100 hadiths and eight chapters are bundled with the app: Arabic text, translations, narrators and references work without internet. Browse by chapter, search by word or number, resume reading, save favorites, track progress and share a reading. Text follows the iPhone's Dynamic Type setting. Preferences and progress stay on the device.

## Install on your own iPhone

**A GitHub download is not a one-tap iPhone install.** iOS requires the app to be signed and provisioned for your phone, or distributed through TestFlight/the App Store. Android keystores and Google Play fingerprints cannot sign iPhone apps.

The shortest route for one phone is a **Mac with Xcode 16 or later**:

1. Open `ios/SmallDeeds.xcodeproj`. (Choose an iPhone simulator and press Run to try the app without signing.)
2. In Xcode Settings → Accounts, sign in to **your own** Apple Account. In the SmallDeeds target → Signing & Capabilities, enable automatic signing, select your team, and choose an available bundle identifier registered to that team. The initial ID matches the Android package only as a naming convention.
3. Connect and trust your iPhone, enable Developer Mode on the phone if prompted, select the iPhone as the run destination, and press **Run**. A free Personal Team can be used for limited, short-lived testing on your own device.

### Export a signed installer for registered devices

With an enrolled Apple Developer Program team, register the intended iPhone(s) with Apple and configure signing in Xcode. On that Mac, from the repo root:

```sh
ios/tools/export-device-ipa.sh YOUR_TEAM_ID YOUR_REGISTERED_BUNDLE_ID
```

This archives the real device target, exports for **Release Testing** (Ad Hoc), verifies the signature and embedded device profile, and writes **`ios/private-export/SmallDeeds.ipa`**. Install that signed file on a listed phone with Apple Configurator on a Mac. If a device isn't listed in the profile, register it and export again. For a wider audience, archive in Xcode and distribute through **App Store Connect → TestFlight** instead; testers install using an invitation, not a Git link.

**Privacy:** this repository is public. A signed Ad Hoc IPA embeds a provisioning profile with registered device identifiers. Keep the signed export private; never commit Apple private keys, `.p12` files, `.p8` keys, passwords or provisioning profiles. The export script uses Xcode's local keychain/account and does not upload anything.

### Public package for signing

On a Mac with Xcode, `ios/tools/package-for-signing.sh` builds **arm64 for `iphoneos`**, validates the platform, executable and bundled catalog, and packages `Payload/SmallDeeds.app` at **`ios/installers/SmallDeeds-for-signing.ipa`**. This is the only IPA path intended for public Git: it contains compiled code, **no device profile**, and is **not directly installable**. Use the signed export procedure above for an installer.

The **Build iPhone package** GitHub Actions workflow tests the library and builds this same IPA on a Mac. It runs without Apple secrets. To save a new unsigned build in Git, run the workflow with **save_package** on a non-default branch, or include `[save-iphone-package]` in an iOS change's push commit message on that branch. Otherwise the IPA is a workflow artifact only. CI never signs or commits a private export.

### Maintain the reading library

`app/src/main/java/com/example/data/HadithsData.kt` is the source of truth. Run `python3 ios/tools/sync_catalog.py` after editing it. `python3 ios/tools/sync_catalog.py --check` checks the committed snapshot; no Python or network access is required at app runtime. `ios/Tests/LibraryChecks.swift` exercises catalog decoding, daily selection, search, bookmarks and read-state persistence on a Mac.
