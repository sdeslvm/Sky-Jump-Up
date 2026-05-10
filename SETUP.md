# Doodle Jump - Setup & Build Guide

## Prerequisites

- **Android Studio**: Hedgehog or later
- **Android SDK**: API 34 (target), API 24+ (minimum)
- **JDK**: 11+
- **Gradle**: 8.4+

## Installation Steps

### 1. Clone/Open Project
```bash
cd /Users/alex/LocalDoc/alexey/mini-games/doodle-j
```

### 2. Open in Android Studio
- File → Open → Select project directory
- Wait for Gradle sync

### 3. Configure Android SDK (if needed)
- Android Studio should auto-detect SDK
- If not: Settings → Appearance & Behavior → System Settings → Android SDK
- Install Android API 34

### 4. Generate Gradle Wrapper (if needed)
```bash
# The gradle wrapper should be copied from 2048 project
# If missing, Android Studio can regenerate it:
# - Tools → Android → Sync Now
```

### 5. Build & Run

**Option A: Android Studio**
- Click "Run" button (Shift + F10)
- Select emulator or physical device
- App should start on main menu

**Option B: Command Line**
```bash
./gradlew assembleDebug
./gradlew installDebug

# Or use ADB directly
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Troubleshooting

### Issue: "Cannot find R class"
**Solution**:
- Go to Build → Clean Project
- Build → Rebuild Project

### Issue: Gradle sync fails
**Solution**:
- File → Sync Now
- Or: Tools → Android → Sync Now
- Check Build Output tab for errors

### Issue: "Minimum supported Gradle version is 8.4"
**Solution**:
- Android Studio will suggest upgrade
- Click "Use Gradle 8.4" or
- Update gradle-wrapper.properties

### Issue: App crashes on startup
**Solution**:
- Check Logcat tab for error details
- Common issues:
  - Missing resources (should be auto-generated)
  - Wrong package name in manifest
  - Missing dependencies

## Project Structure Check

Verify all essential files are present:

```
✓ app/build.gradle.kts - App build config
✓ app/src/main/AndroidManifest.xml - Manifest
✓ app/src/main/java/com/example/doodlejump/ - All Kotlin files
✓ app/src/main/res/drawable/ - 38 PNG images
✓ app/src/main/res/values/ - resources.xml files
✓ build.gradle.kts - Root build config
✓ settings.gradle.kts - Project settings
✓ gradle/ - Wrapper files
✓ gradle.properties - Properties
```

## Development

### Modifying Game Logic
- Edit: `viewmodel/GameViewModel.kt`
- Control: gravity, jump power, platform generation

### Modifying UI
- Edit: `ui/screen/*.kt` files
- All screens use image-based layouts

### Regenerating Graphics
```bash
python3 generate_graphics.py
```
New images will be in `app/src/main/res/drawable/`

### Adding Settings
1. Add to `SoundSettings` data class
2. Add toggle to `SettingsScreen`
3. Add button images to `generate_graphics.py`

## Testing

### Manual Testing
1. Open menu → verify all buttons work
2. Play → character should jump on platforms
3. Collect bonuses → should see effects
4. Fall → game over screen appears
5. Settings → toggle music/sfx
6. Achievements → view unlocked achievements

### Debug Mode
- Use Android Studio's debugger
- Set breakpoints in Kotlin files
- Watch variable values during gameplay

## Publishing

### Prepare for Release
1. Update version in `app/build.gradle.kts`:
   ```kotlin
   versionCode = 2
   versionName = "1.1"
   ```

2. Create signed APK:
   - Build → Generate Signed APK/Bundle
   - Create/select keystore
   - Select Release build type
   - Configure signing

### Upload to Play Store
- Google Play Console
- Create app listing
- Upload signed APK
- Fill in metadata
- Submit for review

## Support

If you encounter issues:
1. Check Logcat for error messages
2. Review error stack trace
3. Check resources are generated
4. Verify package name matches manifest
5. Try clean build: `./gradlew clean build`

## Quick Commands

```bash
# Clean build
./gradlew clean build

# Just assemble (no install)
./gradlew assembleDebug

# Run tests (if added)
./gradlew test

# Generate Proguard mapping
./gradlew releaseProguardMapping

# Build release APK
./gradlew assembleRelease
```

---

**Ready to build!** 🚀
