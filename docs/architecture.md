# How Atlas works

A setting has a stable identity such as `global/animator_duration_scale`. The translated title can change while the same favorite, original value and editing rules stay attached to that identity.

## Read path

| Stage | Responsibility |
| --- | --- |
| [SettingsReader](../app/src/main/java/app/atlas/settings/SettingsReader.kt) | Reads the private snapshot, queries Android and overlays readable values. Direct readings take precedence. |
| [Snapshot](../app/src/main/java/app/atlas/settings/Snapshot.kt) | Accepts a write-only pipe from the shell UID. Saves a filtered import with an atomic file replacement. |
| [SnapshotFormat](../app/src/main/java/app/atlas/settings/SnapshotFormat.kt) | Defines the read commands and section markers, masks sensitive values and rejects imports without the end marker or core tables. |
| [RootSnapshot](../app/src/main/java/app/atlas/settings/RootSnapshot.kt) | Runs the fixed read command on demand, checks the exit status and requires all five sections before replacement. |
| [Catalog](../app/src/main/java/app/atlas/settings/Catalog.kt) and [Labels](../app/src/main/java/app/atlas/settings/Labels.kt) | Resolve display text, group hints and search terms. Unrecognized keys remain searchable by their raw names. |

## Write path

[EditPolicy](../app/src/main/java/app/atlas/settings/EditPolicy.kt) defines accepted choices by full identifier. The editor appears only for a recognized current value. [SettingDetails](../app/src/main/java/app/atlas/settings/SettingDetails.kt) presents a preview and asks for confirmation. Snapshot-only rows offer manual commands.

For a direct edit, [Store](../app/src/main/java/app/atlas/settings/Store.kt) checks permission and allowed values, reads the current setting again and rejects a stale preview. After Android accepts a write, Atlas saves the original value locally and checks the result. The check and write are separate Android calls. A concurrent external change can still occur between them. Manual ADB edits bypass this path.

## Extend the catalog

1. Check the exact key and table on a device. Record the Android version and whether the key is vendor-specific. Share a minimal example with no identifiers.
2. Add `label_<key>` and optional `detail_<key>` resources in each [translation](translations.md). Map them to the raw key in [Labels.kt](../app/src/main/java/app/atlas/settings/Labels.kt). Labels are shared across namespaces. Explain any ambiguity in the description.
3. Verify the first matching category rule and search for both the translated label and raw key. Categories are navigation aids and do not authorize changes.
4. For a new editor, add only the supported values for the specific table and key in [EditPolicy.kt](../app/src/main/java/app/atlas/settings/EditPolicy.kt). Verify that another table with the same key stays read-only.
5. Add [tests](../app/src/test/java/app/atlas/settings/CatalogTest.kt) for a recognized value, an unknown value and the wrong namespace. On a test device, verify read-back and restoration of the original value.

## Presentation

[MainActivity](../app/src/main/java/app/atlas/settings/MainActivity.kt) owns the app theme and lifecycle. [Home](../app/src/main/java/app/atlas/settings/Home.kt) hosts search, filters and the catalog. [AccessSheet](../app/src/main/java/app/atlas/settings/AccessSheet.kt) explains setup. [Languages](../app/src/main/java/app/atlas/settings/Languages.kt) uses Android’s per-app language selection on API 33+ and a local preference on older devices.

[Back to Atlas](../README.md)
