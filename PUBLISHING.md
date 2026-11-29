# Publish Small Deeds, Big Rewards

**For Google AI Studio:** use the **existing Android project** linked to the Play app `com.aistudio.smalldeeds.kfkjqo`. Make sure that project has the updated `app/build.gradle.kts` and Gradle wrapper from this checkout. A change in Git alone does not change the project open in AI Studio.

In **Settings → Publish → Publish to Play Store**, use the Play developer account with release access to that app. AI Studio manages signing and publishes to **internal testing**; production rollout is a separate step in Play Console. [1](https://ai.google.dev/gemini-api/docs/aistudio-android) Leave the manual signing variables below unset for managed signing. Don't paste fingerprints into Gradle or generate a new key to retry.

## If Play rejects the upload

- **Wrong signing key:** Compare the certificate on the submitted build with **Play Console → App signing → Upload key → SHA-256 certificate fingerprint**. The **App signing key** above it is for the APKs Play delivers to devices. The two keys can be different. If the upload signer is wrong, use the original project/signer or the matching upload keystore. Only consider an **upload key reset** with the account owner if that key really is lost; don't upgrade the app signing key for this error.
- **Version code already used:** Check the highest code in Play's App bundle explorer across tracks. This checkout uses `versionCode = 7`. If it has been used, set `versionCode` in `app/build.gradle.kts` to an unused higher integer and rebuild. Changing `versionName` alone won't help.
- **Anything else:** Capture the first error under Publish (or Gradle's `What went wrong` section) and whether it happened while **building, signing, or uploading**. For a key mismatch, the expected/actual fingerprints in the error are safe to share. Never share a keystore, its base64 encoding, passwords or account tokens.

The `09:D5:…:BF:E3` fingerprint in the supplied Digital Asset Links JSON associates a **website** with the installed app. There is no App Links intent filter in this manifest; hosting `assetlinks.json` isn't needed to publish. Also, the checked-in `upload_certificate.pem` is a **public** certificate labelled `Android Debug` (SHA-256 `BB:59:…:F0:73`), not a private key or proof of what Play currently expects.

## Manual signed bundle (only if publishing outside AI Studio)

Use Android Studio's **Build → Generate Signed App Bundle or APK → Android App Bundle**, select your **existing registered upload keystore**, and choose the `release` variant. Or use the wrapper with JDK 17+ and Android SDK Platform 36.1:

1. Set `KEYSTORE_PATH` to the keystore's absolute path outside this repo and `KEY_ALIAS` to its actual alias. Supply `STORE_PASSWORD` and `KEY_PASSWORD` privately through the build environment, **not** in source or a command committed to Git. The alias defaults to `upload`; if credentials are supplied without a path, Gradle looks for `my-upload-key.jks` at the project root.
2. Build and inspect the **actual bundle** before uploading:

   ```sh
   ./gradlew :app:bundleRelease
   bundle=app/build/outputs/bundle/release/app-release.aab
   jarsigner -verify "$bundle"
   keytool -printcert -jarfile "$bundle"
   ```

   Look for `jar verified` (not `jar is unsigned`) and match the signer's **SHA-256** to Play's **Upload key** value. Without either an external signer or the keystore configuration, a standalone release bundle is **unsigned**. Play App Signing does not accept an unsigned upload.
