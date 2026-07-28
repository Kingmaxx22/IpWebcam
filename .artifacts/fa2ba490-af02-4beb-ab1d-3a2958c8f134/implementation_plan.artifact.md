# Fix Unresolved reference 'android' in build.gradle.kts

The error `Unresolved reference 'android'` at line 3 of `app/build.gradle.kts` is caused by the missing `kotlin-android` plugin definition in the Version Catalog (`gradle/libs.versions.toml`). While the plugin is used in the build script, it hasn't been defined in the catalog.

## Proposed Changes

### [Component Name] Gradle Configuration

#### [MODIFY] [libs.versions.toml](file:///C:/Users/user/AndroidStudioProjects/IpWebcam/gradle/libs.versions.toml)
- Add `kotlin-android` plugin definition to the `[plugins]` section.

#### [MODIFY] [root build.gradle.kts](file:///C:/Users/user/AndroidStudioProjects/IpWebcam/build.gradle.kts)
- Add `kotlin-android` to the root `plugins` block with `apply false` to ensure consistency and availability across modules.

## Verification Plan

### Automated Tests
- Run `./gradlew help` to verify that the build configuration is valid and can be parsed without errors.
- Run `./gradlew :app:assembleDebug` to ensure the project builds successfully.

### Manual Verification
- Verify that the `Unresolved reference 'android'` error no longer appears in Android Studio.
