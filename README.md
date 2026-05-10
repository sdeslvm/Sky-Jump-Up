# Doodle Jump - Android Game

Infinite jumping game with beautiful image-based UI. Navigate platforms, collect bonuses, and climb as high as possible!

## 🎮 Game Features

### Gameplay
- **Auto-jumping**: Character automatically jumps when landing on platforms
- **Responsive Controls**: Tap left/right sides of screen to move character
- **Dynamic Difficulty**: Platform density and types increase with height
- **Bonuses**: Spring (high jump), Rocket (fast ascent), Shield (protection)
- **Enemies**: Monsters patrol platforms, avoided with shield or by jumping

### Platform Types
- **Normal**: Standard brown platforms
- **Moving**: Oscillate left/right
- **Breakable**: Disappear after you land
- **Spring**: Extra-high jump boost

### Achievements
- **Tier 1**: Reach 100 height
- **Tier 2**: Reach 500 height
- **Tier 3**: Reach 1000 height

### Settings
- Music toggle
- Sound effects toggle

## 📁 Project Structure

```
doodle-j/
├── app/
│   ├── src/main/java/com/example/doodlejump/
│   │   ├── MainActivity.kt - App entry point
│   │   ├── data/ - Game models (Character, Platform, etc.)
│   │   ├── viewmodel/ - Game, Settings, Achievement ViewModels
│   │   ├── ui/screen/ - All UI screens
│   │   └── navigation/ - Navigation graph
│   ├── src/main/res/
│   │   ├── drawable/ - 38 PNG images (all UI elements)
│   │   └── values/ - Colors, strings, themes
│   └── build.gradle.kts
├── gradle/ - Gradle wrapper
├── build.gradle.kts - Root build config
├── settings.gradle.kts
├── generate_graphics.py - Image generation script
└── README.md
```

## 🎨 Graphics

All 38 PNG images are **pre-generated** and included:
- 6 backgrounds (1080x1920)
- 8 menu buttons (280x100 or 200x80)
- 4 toggle buttons (200x80)
- Game elements (character, platforms, bonuses, monsters)
- Achievement blocks (240x280, locked/unlocked)

### Regenerate Graphics
```bash
python3 generate_graphics.py
```
Images will be created in `app/src/main/res/drawable/`

## 🚀 Build & Run

### Requirements
- Android Studio Hedgehog or later
- Android SDK 34+
- Gradle 8.4+

### Steps
1. Open project in Android Studio
2. Sync gradle files
3. Run on emulator or device

```bash
# Or via command line
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 🎯 Game Controls

- **Tap left side** → Move character left
- **Tap right side** → Move character right
- **Automatic jumping** on platform contact

## 📊 Architecture

### Core Components

**GameViewModel**
- Physics simulation (gravity, jumping)
- Collision detection
- Platform/monster generation
- Bonus handling

**SettingsViewModel**
- Music enabled/disabled
- Sound effects enabled/disabled

**AchievementViewModel**
- Track achievement unlock status
- Height-based achievement progression

### Navigation
- Compose Navigation with NavHost
- Routes: menu → game → gameOver → settings → achievements

### Game Loop
- 60 FPS (16ms tick)
- Character visual at y=1800, platforms scroll
- Collision detection every frame
- Monster AI (simple horizontal patrol)

## 🎨 Visual Design Philosophy

**Image-Based UI**: All UI elements are pre-rendered PNG images
- No Canvas drawing for UI
- Better performance
- Complete visual control
- Easy to customize (regenerate or swap images)

**Adaptive Layout**: Uses Compose modifiers for responsive positioning
- Supports all screen orientations
- Works on phones and tablets
- Proper scaling without distortion

## 🔧 Customization

### Change Game Difficulty
Edit `GameViewModel.kt`:
- Increase gravity: `0.5f` → higher value
- Adjust jump power: `-15f` → more negative
- Change platform spacing in `generateInitialPlatforms()`

### Change Graphics
1. Edit `generate_graphics.py`
2. Run the script to regenerate PNGs
3. Images update automatically in build

### Add New Features
- New platform types: Add to `PlatformType` enum
- New bonuses: Add to `BonusType` enum
- New achievements: Add to `createDefaultAchievements()`

## 📝 Notes

- Character auto-wraps horizontally
- Game ends when falling off bottom
- Shield protects from one monster hit
- Rocket boosts for 3 seconds
- Breakable platforms remove themselves after landing

## 📦 Dependencies
- Jetpack Compose (latest BOM)
- Compose Navigation
- Android Core KTX
- Lifecycle Runtime
- Material 3

## 📄 License
This is an educational project for learning Android game development.

---

**Ready to play?** Build, install, and climb as high as you can! 🚀
