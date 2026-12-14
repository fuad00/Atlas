# Release guide

The public application ID is `com.fuad00.atlas`. GitHub and F-Droid build from the same source tree. F-Droid inclusion is pending submission and review.

## Verify a GitHub download

Download the APK and matching checksum from [Releases](https://github.com/fuad00/Atlas/releases). On macOS, run these commands in the download directory. Linux users can use `sha256sum -c` for the first command.

```sh
shasum -a 256 -c Atlas-1.2.1.apk.sha256
apksigner verify --print-certs Atlas-1.2.1.apk
```

Compare the SHA-256 certificate digest against [the release fingerprint](signing-cert.sha256). The APK checksum changes with every version. The signing certificate identifies the publisher across versions.

## Cut a release

1. Update `versionName` and increment `versionCode` in [app/build.gradle.kts](../app/build.gradle.kts). Add localized changelogs under [Fastlane metadata](../fastlane/metadata/android/) named after the integer version code.
2. Optionally write release notes in `docs/releases/vX.Y.md`. Without a file, GitHub generates the notes.
3. Merge reviewed changes into main and check the Android workflow. Create a tag matching the version name. For example, use `git tag v1.3` and `git push origin v1.3` for version 1.3.

The [release workflow](../.github/workflows/release.yml) accepts tags like `v1.3` or `v1.3.1`. It runs tests and lint, builds an unsigned release, then checks the application ID and version before signing. It verifies the certificate and publishes the signed APK and SHA-256 file. GitHub provides the source archives. The workflow does not upload intermediate build artifacts.

The release environment is restricted to version tags. The signing step uses the environment secrets `ATLAS_KEYSTORE_BASE64` and `ATLAS_KEYSTORE_PASSWORD` for a PKCS12 store with alias `atlas`. Never commit signing material. Restrict tag creation to trusted maintainers and review the complete tagged commit before pushing.

## F-Droid

The build needs JDK 21 and Android SDK 37. Run `./gradlew :app:assembleRelease` to build the unsigned APK without GitHub credentials. The build omits Git revision data and encrypted dependency information. The repository provides English and Russian descriptions and English screenshots using the [Fastlane structure](https://f-droid.org/docs/All_About_Descriptions_Graphics_and_Screenshots/).

For a [request for packaging](https://f-droid.org/docs/Submitting_to_F-Droid_Quick_Start_Guide/), provide the repository URL, release tag, application ID and Apache-2.0 license. Verify [reproducibility](https://f-droid.org/docs/Reproducible_Builds/) with F-Droid before assuming that downloads from both channels can update one another. Android requires compatible signing identities.

[Back to Atlas](../README.md)
