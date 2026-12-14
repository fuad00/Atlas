# ![Atlas — Android settings explorer](docs/hero.svg)

**Find the Android setting behind a feature, check its value on your phone, and see what you can change.**

Android menus vary by manufacturer and software version. If a guide mentions `animator_duration_scale`, paste it into Atlas to see which table holds it on your device and what value you would need to restore.

**Android 9+** · **Kotlin + Jetpack Compose** · **Offline** · **No root required**

[Download Atlas](https://github.com/fuad00/Atlas/releases/latest) · [Get started](#get-started) · [Access and privacy](#access-and-privacy) · [Add a language](docs/translations.md) · [How Atlas works](docs/architecture.md)

<p align="center">
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/1-catalog.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1-catalog.png" width="31%" alt="Atlas catalog showing Android setting names, raw keys, current values and favorites" /></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/2-filters.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2-filters.png" width="31%" alt="Filters set to Display and appearance in the Global table" /></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/3-change.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3-change.png" width="31%" alt="Reviewing a change in animator duration scale from 1× to 0.5× before confirmation" /></a>
</p>

<p align="center">
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/1-catalog.png">Catalog</a> · <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/2-filters.png">Filters</a> · <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/3-change.png">Change preview</a>
  <br><sub>Open any screen at full size. The examples use sample data.</sub>
</p>

## Get started

Install the [signed APK from GitHub Releases](https://github.com/fuad00/Atlas/releases/latest) or open the project in Android Studio and run the **app** configuration on a phone or emulator. The official GitHub package is `com.fuad00.atlas`. You can browse immediately and decide later whether to grant additional access.

### Try the animation example

1. Search for **Animator duration scale** or paste `animator_duration_scale`. You can also filter by **Display and appearance** and **Global**.
2. Tap the star beside the row to save it to Favorites. Open the row to check the raw value and whether it came from the last refresh or a saved snapshot.
3. If the editor is available, select **0.5×** to preview the change. At this scale, animations that honor the setting take half their normal time. Close the sheet to leave the value alone.
4. If you confirm an in-app change, Atlas reads the setting back. Open **My changes** to restore the original value.

The same key can appear in several Android tables. Atlas tracks each **table and key** pair separately. Available settings vary by phone, firmware and permissions. A successful read-back confirms the stored value. The device maker decides how the feature behaves.

## Access and privacy

| What you want to do | What Atlas uses |
| --- | --- |
| Browse, search and star settings | Values Android exposes to the app |
| Find more keys | A snapshot imported through ADB from a computer |
| Refresh a snapshot without a computer | An optional, confirmed root request on a rooted device |
| Edit a supported System value | Android’s **Modify system settings** permission |
| Edit a supported Secure or Global value | A one-time ADB command or an optional development permission |

Snapshots include **System**, **Secure**, **Global**, **DeviceConfig** and **getprop**. The last two are read-only. The **Editable** filter shows settings with known choices. An unsupported value stays read-only even if the key is familiar.

<details>
<summary><strong>Import a snapshot and manage permissions</strong></summary>

Connect one device, authorize USB debugging and open **Access**. Run the displayed command in a POSIX terminal with [Android SDK Platform Tools](https://developer.android.com/tools/releases/platform-tools). On macOS, the included [refresh script](Refresh%20Atlas.command) performs the same import. Check the timestamp in Atlas when it finishes.

**Refresh** reads what Android currently exposes. Repeat the import to update snapshot-only rows. On a rooted device, **Refresh with root** runs a fixed set of read commands after confirmation. Atlas never edits through root. A root manager may remember the grant for the entire app.

For an occasional edit, use the commands in the setting’s details. Manual ADB changes have no in-app undo history. The optional `WRITE_SECURE_SETTINGS` grant is broader than the editor. You can revoke it at any time.

```sh
adb shell pm revoke com.fuad00.atlas android.permission.WRITE_SECURE_SETTINGS
```

</details>

Atlas has no internet permission. It masks most text values and likely identifiers before saving a snapshot privately. **Keep snapshots private** because keys and numeric values can still reveal device details. **Delete snapshot** clears the cached import. Favorites and undo history are stored separately. Restore any changes you want to reverse before clearing app data or uninstalling.

## Build and test

Use JDK 21 and Android SDK 37. From the project root, run

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Install `app/build/outputs/apk/debug/app-debug.apk` on a connected device with `./gradlew installDebug`. On Windows use `gradlew.bat`. Release builds are unsigned by default.

## Contribute

- **Translate Atlas** by adding [three Android resource files and one locale entry](docs/translations.md). The language picker reads the same registry as Android.
- **Explain another key** by adding its label and optional description to the [catalog](app/src/main/res/values/catalog.xml). Labels and edit permissions are independent.
- **Add a supported control** using the [architecture guide](docs/architecture.md). Include the Android table, accepted values and a test for an unexpected value.


## Releases and license

GitHub Actions builds and signs the APK from each version tag. See the [release guide](docs/releases.md) for verification, signing and F-Droid metadata.

Atlas is licensed under [Apache 2.0](LICENSE).
