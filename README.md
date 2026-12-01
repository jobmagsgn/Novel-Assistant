# Novel Assistant

An offline-first novel-writing app for beginners. It ships on Android first, then on desktop (Windows/macOS/Linux) from the same Kotlin Multiplatform codebase. No account, no server: everything stays on your device.

`SPEC.md` is the single source of truth for features and phases.

## Status

| Phase | Scope | Status |
|---|---|---|
| 1 | Scaffold, data model, SQLDelight schema + migrations, CI APK build | ✅ Done |
| 2 | Project/chapter/scene management, editor, autosave | ⏳ Next |
| 3 | Revisions, diff, restore, milestones | — |
| 4 | Story Bible + Timeline UI | — |
| 5 | Continuity checker + Issues panel | — |
| 6 | Compile/export | — |
| 7 | Beginner features | — |
| 8 | Backup/import/search, polish, performance | — |
| 9 | Optional AI analyzer | — |
| 10 | Desktop app | — |

### What Phase 1 delivers
- **Kotlin Multiplatform project:** `shared` (all logic plus the shared Compose UI) with Android and desktop-JVM targets, and a thin `androidApp` shell.
- **Complete core data model** (`shared/.../domain/model`): Project → Part → Chapter → Scene, tags, and the Story Bible (characters, locations, items, lore) with aliases, typed and chapter-scoped attributes, relationships, appearances, and timeline events.
- **SQLDelight schema v1** (`shared/src/commonMain/sqldelight/`). Foreign keys with cascading deletes, plus write-ahead logging (WAL) on Android.
- **Repositories behind interfaces** (`domain/repository`), with SQLDelight implementations that expose `Flow`s. Wired with Koin.
- **A working Material 3 screen** for creating, listing and deleting novels, which proves the whole stack runs on a device.
- **19 unit tests:**
  - word counting
  - every repository
  - cascade deletes, and POV references being cleared when a character is deleted
  - metadata updates never overwriting prose
  - schema version, and migration from every snapshot
  - the full dependency-injection graph resolving
- **GitHub Actions:** tests, a migration check and a signed release APK on every push to `main`.

## Download the APK
1. Open the repo's **Actions** tab → **Android** workflow → the latest green run on `main`.
2. Scroll to **Artifacts** and download **novel-assistant-release-apk**. It is a zip containing `novel-assistant-0.1.<run>.apk`.
3. On your phone, open the APK and allow "Install unknown apps" for your browser or file manager when prompted.

Each CI run uses its run number as the `versionCode`, so newer builds install over older ones and keep your data. This only works if every build is signed with the same keystore.

If the file is named `…-UNSIGNED.apk`, the signing secrets are missing and Android will refuse to install it (see below).

## Release signing (one-time setup)
CI signs the APK with a keystore stored in **repo secrets**. The keystore and passwords are never in the repo; `.gitignore` blocks `*.jks`, `*.keystore` and `*.b64` files.

1. **Generate the keystore** on your own computer (needs a JDK):
   ```bash
   keytool -genkeypair -v -storetype PKCS12 \
     -keystore novel-assistant-release.jks \
     -alias novelassistant -keyalg RSA -keysize 4096 -validity 10000
   ```
   With PKCS12, the key password is the same as the keystore password.
2. **Base64-encode it:**
   - macOS: `base64 -i novel-assistant-release.jks | pbcopy`
   - Linux: `base64 -w 0 novel-assistant-release.jks > keystore.b64`
   - Windows PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("novel-assistant-release.jks")) | Set-Clipboard`
3. **Add the secrets:** GitHub → repo → **Settings → Secrets and variables → Actions → New repository secret**:
   `KEYSTORE_BASE64` (the base64 text), `KEYSTORE_PASSWORD`, `KEY_ALIAS` (`novelassistant`), `KEY_PASSWORD` (same as the keystore password).
4. ⚠️ **Back up the `.jks` file and its password** together, outside the repo (a password manager or encrypted backup). If you lose either, you can never install an update over the existing app. You would have to uninstall it, which deletes your novels from the device.

## Build locally
Requirements: JDK 17 or newer (CI uses 21), and the Android SDK with platform 37 (`local.properties` → `sdk.dir=…`).

```bash
./gradlew :shared:desktopTest                 # fast JVM unit tests
./gradlew :shared:testAndroidHostTest         # commonTest on the Android host
./gradlew :shared:verifySqlDelightMigration   # migrations reproduce the current schema
./gradlew :androidApp:assembleDebug           # debug APK (app id app.novelassistant.debug)
./gradlew :androidApp:assembleRelease         # unsigned unless KEYSTORE_PATH etc. are set
```

To sign locally, export `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` before `assembleRelease`.

## Project layout
```
shared/                 all business logic + shared Compose UI
  src/commonMain/kotlin/app/novelassistant/
    domain/model        plain data classes
    domain/repository   repository interfaces
    data/db             driver factory, row → model mappers
    data/repository     SQLDelight implementations
    di                  Koin modules (platformModule() is expect/actual)
    ui                  Compose screens + ViewModels
    util                WordCounter, AppClock, IdGenerator
  src/commonMain/sqldelight/
    app/novelassistant/db/*.sq   schema + queries
    databases/N.db               snapshot of each released schema version
  src/androidMain, src/desktopMain   platform SQLite drivers
  src/commonTest, src/desktopTest    unit tests
androidApp/             thin Android shell (Application + MainActivity)
.github/workflows/      CI
```

## Changing the database schema
Never edit a released schema without a migration. Your novels live in that database.
1. Edit the `.sq` files to describe the **new** schema.
2. Add `migrations/N.sqm` (next to the `.sq` files) containing the SQL that upgrades version N to N+1.
3. Run `./gradlew :shared:verifySqlDelightMigration :shared:desktopTest`.
4. When that version ships, snapshot it with `./gradlew :shared:generateCommonMainNovelDatabaseSchema`. This writes `databases/<N+1>.db`; commit it.

## Known gaps (Phase 1)
- The UI is a placeholder project list. Chapters, scenes and the editor come in Phase 2.
- Write-ahead saves and crash recovery for unsaved editor text come with the editor in Phase 2. The database already uses SQLite WAL, so committed data survives crashes.
- R8/minification is disabled for release builds until it can be verified on a device. The APK is about 10 MB.
- There is no automated on-device or UI test yet. The DI-graph test catches wiring errors, but launch is verified manually.
- Light and dark themes only. Sepia and font options come in Phase 2.
